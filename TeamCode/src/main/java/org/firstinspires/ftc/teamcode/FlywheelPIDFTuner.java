
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

@Config
@TeleOp(name = "Flywheel PIDF Tuner", group = "Tuning")
public class FlywheelPIDFTuner extends LinearOpMode {

    // ================= VELOCIDADE =================

    public static double targetVelocity = 750;

    // true = mede velocidade máxima com potência 100%
    public static boolean measureMax = false;

    // ================= SHOOTER A =================

    public static double kP_A = 0.0005;
    public static double kI_A = 0.0;
    public static double kD_A = 0.0;
    public static double kF_A = 0.0005154639;

    // ================= SHOOTER B =================

    public static double kP_B = 0.0005;
    public static double kI_B = 0.0;
    public static double kD_B = 0.0;
    public static double kF_B = 0.0005154639;

    // Limite do termo integral
    public static double integralLimit = 0.2;

    private DcMotorEx shooterA;
    private DcMotorEx shooterB;

    private ControladorPIDF controleA;
    private ControladorPIDF controleB;

    private final ElapsedTime timer = new ElapsedTime();

    @Override
    public void runOpMode() {

        telemetry = new MultipleTelemetry(
                telemetry,
                FtcDashboard.getInstance().getTelemetry()
        );

        shooterA = hardwareMap.get(DcMotorEx.class, "shooterA");
        shooterB = hardwareMap.get(DcMotorEx.class, "shooterB");

        // Mesmo sentido utilizado no subsistema principal
        shooterB.setDirection(DcMotor.Direction.REVERSE);

        for (DcMotorEx motor : new DcMotorEx[]{shooterA, shooterB}) {

            motor.setZeroPowerBehavior(
                    DcMotor.ZeroPowerBehavior.FLOAT
            );

            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        controleA = new ControladorPIDF(shooterA);
        controleB = new ControladorPIDF(shooterB);

        telemetry.addLine("Flywheel PIDF Tuner");
        telemetry.addLine("Dois motores inicializados");
        telemetry.update();

        waitForStart();

        timer.reset();

        while (opModeIsActive()) {

            double dt = Math.min(timer.seconds(), 0.1);
            timer.reset();

            double velocidadeA = Math.abs(shooterA.getVelocity());
            double velocidadeB = Math.abs(shooterB.getVelocity());

            if (measureMax) {

                shooterA.setPower(1.0);
                shooterB.setPower(1.0);

                controleA.potencia = 1.0;
                controleB.potencia = 1.0;

                controleA.maxVelSeen = Math.max(
                        controleA.maxVelSeen,
                        velocidadeA
                );

                controleB.maxVelSeen = Math.max(
                        controleB.maxVelSeen,
                        velocidadeB
                );

            } else {

                // Controle PIDF independente
                controleA.atualizar(
                        targetVelocity,
                        dt,
                        kP_A, kI_A, kD_A, kF_A
                );

                controleB.atualizar(
                        targetVelocity,
                        dt,
                        kP_B, kI_B, kD_B, kF_B
                );
            }

            // ================= TELEMETRIA =================

            telemetry.addLine("========== SHOOTER A ==========");

            telemetry.addData("Alvo", "%.1f", targetVelocity);
            telemetry.addData("Velocidade", "%.1f", velocidadeA);
            telemetry.addData("Erro", "%.1f",
                    targetVelocity - velocidadeA);
            telemetry.addData("Potencia", "%.3f",
                    controleA.potencia);

            telemetry.addData("Maximo medido", "%.1f",
                    controleA.maxVelSeen);

            telemetry.addData("kF sugerido", "%.7f",
                    controleA.maxVelSeen > 0
                            ? 1.0 / controleA.maxVelSeen : 0);

            telemetry.addLine("========== SHOOTER B ==========");

            telemetry.addData("Alvo", "%.1f", targetVelocity);
            telemetry.addData("Velocidade", "%.1f", velocidadeB);
            telemetry.addData("Erro", "%.1f",
                    targetVelocity - velocidadeB);
            telemetry.addData("Potencia", "%.3f",
                    controleB.potencia);

            telemetry.addData("Maximo medido", "%.1f",
                    controleB.maxVelSeen);

            telemetry.addData("kF sugerido", "%.7f",
                    controleB.maxVelSeen > 0
                            ? 1.0 / controleB.maxVelSeen : 0);

            telemetry.addLine("==============================");

            telemetry.addData("Modo", measureMax
                    ? "MEDINDO VELOCIDADE MAXIMA"
                    : "PIDF ATIVO");

            telemetry.update();
        }

        shooterA.setPower(0);
        shooterB.setPower(0);
    }

    // =====================================================
    // CONTROLADOR PIDF INDIVIDUAL
    // =====================================================

    private class ControladorPIDF {

        private final DcMotorEx motor;

        private double integral = 0;
        private double erroAnterior = 0;

        private double potencia = 0;
        private double maxVelSeen = 0;

        ControladorPIDF(DcMotorEx motor) {
            this.motor = motor;
        }

        void atualizar(
                double alvo,
                double dt,
                double kP,
                double kI,
                double kD,
                double kF
        ) {

            if (alvo <= 0) {
                parar();
                return;
            }

            double velocidade = Math.abs(motor.getVelocity());

            double erro = alvo - velocidade;

            // Feedforward
            double feedforward = kF * alvo;

            // Integral
            integral += kI * erro * dt;

            integral = clamp(
                    integral,
                    -integralLimit,
                    integralLimit
            );

            // Derivada
            double derivada = dt > 0
                    ? (erro - erroAnterior) / dt
                    : 0;

            erroAnterior = erro;

            // PIDF
            potencia = clamp(
                    feedforward
                            + kP * erro
                            + integral
                            + kD * derivada,
                    0,
                    1
            );

            motor.setPower(potencia);
        }

        void parar() {

            integral = 0;
            erroAnterior = 0;
            potencia = 0;

            motor.setPower(0);
        }
    }

    private static double clamp(
            double valor,
            double minimo,
            double maximo
    ) {
        return Math.max(minimo, Math.min(maximo, valor));
    }
}

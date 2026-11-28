
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.subsystems.subsistemaOuttakePID;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

@Autonomous(name = "AutoAtirar Tag")
public class Auto_Colmeia_Tag extends LinearOpMode {

    private DcMotor motorEsquerdaF;
    private DcMotor motorEsquerdaT;
    private DcMotor motorDireitaF;
    private DcMotor motorDireitaT;

    private DcMotor intake;
    private Servo travaDoShooter;
    private DcMotor shooterA;
    private DcMotor shooterB;

    private subsistemaOuttakePID outtakePID;

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    @Override
    public void runOpMode() {

        motorEsquerdaF = hardwareMap.get(DcMotor.class, "motorEsquerdaF");
        motorEsquerdaT = hardwareMap.get(DcMotor.class, "motorEsquerdaT");
        motorDireitaF = hardwareMap.get(DcMotor.class, "motorDireitaF");
        motorDireitaT = hardwareMap.get(DcMotor.class, "motorDireitaT");

        intake = hardwareMap.get(DcMotor.class, "intake");
        travaDoShooter = hardwareMap.get(Servo.class, "travaDoShooter");

        outtakePID = new subsistemaOuttakePID(hardwareMap);

        shooterA = hardwareMap.get(DcMotor.class, "shooterA");
        shooterB = hardwareMap.get(DcMotor.class, "shooterB");

        motorEsquerdaF.setDirection(DcMotor.Direction.FORWARD);
        motorEsquerdaT.setDirection(DcMotor.Direction.REVERSE);

        motorDireitaF.setDirection(DcMotor.Direction.REVERSE);
        motorDireitaT.setDirection(DcMotor.Direction.REVERSE);

        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        motorEsquerdaF.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorEsquerdaT.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorDireitaF.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorDireitaT.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        iniciarCamera();

        telemetry.addLine("Camera iniciada.");
        telemetry.addLine("Pronto. Aperte START.");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            visionPortal.close();
            return;
        }

        // 1. Lancamento inicial

        atirar();

        sleep(3000);

        travaDoShooter.setPosition(0);

        sleep(1000);

        intake.setPower(0.7);
        sleep(200);
        intake.setPower(0);

        sleep(1000);

        intake.setPower(0.7);
        sleep(700);
        intake.setPower(0);

        sleep(500);

        // 2. Deslocamento e coleta

        frente(100, 0.5);
        tras(350, 0.5);
        frente(500, 0.5);
        esquerda(1450, 0.8);

        sleep(500);

        travaDoShooter.setPosition(1);

        sleep(500);

        intake.setPower(1);

        tras(700, 0.5);
        frente(500, 0.5);
        tras(700, 0.5);
        frente(300, 0.5);
        tras(500, 0.5);
        frente(700, 0.5);

        intake.setPower(0);

        // 3. Retorno para zona de lancamento

        direita(2300, 0.5);
        tras(800, 0.5);

        // 4. Verificacao da AprilTag

        sleep(300);

        boolean colmeiaEmPe = procurarTag(2000);

        visionPortal.close();

        telemetry.addData("Colmeia em pe?", colmeiaEmPe);
        telemetry.update();

        // 5. Decisao da rota

        if (colmeiaEmPe) {

            lancarColetadas();

            estacionar();

        } else {

            direita(800, 0.5);

            frente(2200, 0.5);

            motorEsquerdaF.setPower(0.8);
            motorEsquerdaT.setPower(0.8);
            motorDireitaF.setPower(-0.8);
            motorDireitaT.setPower(-0.8);

            sleep(600);

            pararMotores();

            esquerda(400, 0.5);

            tras(1500, 0.5);

            lancarColetadas();
        }

        pararMotores();
        parar();
    }

    // Detecta qualquer AprilTag dentro do tempo limite

    private boolean procurarTag(long tempogitMs) {

        long limite = System.currentTimeMillis() + tempoMs;

        while (opModeIsActive() && System.currentTimeMillis() < limite) {

            if (!aprilTag.getDetections().isEmpty()) {
                return true;
            }

            sleep(20);
        }

        return false;
    }

    // Inicializacao da camera

    private void iniciarCamera() {

        aprilTag = AprilTagProcessor.easyCreateWithDefaults();

        visionPortal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"),
                aprilTag
        );
    }

    // Segundo lancamento

    private void lancarColetadas() {

        atirar();

        sleep(3000);

        travaDoShooter.setPosition(0);

        sleep(1000);

        intake.setPower(-1);
        sleep(100);
        intake.setPower(1);

        sleep(3000);
    }

    // Estacionamento

    private void estacionar() {

        frente(500, 0.5);
        esquerda(1700, 0.5);
        frente(1700, 0.5);
        esquerda(1000, 0.5);
    }

    // Movimentos do robo

    public void tras(long tempo, double forca) {

        motorDireitaF.setPower(-forca);
        motorEsquerdaF.setPower(-forca);
        motorDireitaT.setPower(-forca);
        motorEsquerdaT.setPower(-forca);

        outtakePID.atualizar();

        sleep(tempo);

        pararMotores();
    }

    public void frente(long tempo, double forca) {

        motorDireitaF.setPower(forca);
        motorEsquerdaF.setPower(forca);
        motorDireitaT.setPower(forca);
        motorEsquerdaT.setPower(forca);

        outtakePID.atualizar();

        sleep(tempo);

        pararMotores();
    }

    public void esquerda(long tempo, double forca) {

        motorDireitaF.setPower(forca);
        motorEsquerdaF.setPower(-forca);
        motorDireitaT.setPower(-forca);
        motorEsquerdaT.setPower(forca);

        outtakePID.atualizar();

        sleep(tempo);

        pararMotores();
    }

    public void direita(long tempo, double forca) {

        motorDireitaF.setPower(-forca);
        motorEsquerdaF.setPower(forca);
        motorDireitaT.setPower(forca);
        motorEsquerdaT.setPower(-forca);

        outtakePID.atualizar();

        sleep(tempo);

        pararMotores();
    }

    public void girarE(long tempo) {

        motorDireitaF.setPower(1);
        motorDireitaT.setPower(1);

        motorEsquerdaF.setPower(-1);
        motorEsquerdaT.setPower(-1);

        outtakePID.atualizar();

        sleep(tempo);

        pararMotores();
    }

    public void girarD(long tempo) {

        motorDireitaF.setPower(-1);
        motorDireitaT.setPower(-1);

        motorEsquerdaF.setPower(1);
        motorEsquerdaT.setPower(1);

        outtakePID.atualizar();

        sleep(tempo);

        pararMotores();
    }

    // Parada dos motores de locomocao

    private void pararMotores() {

        motorDireitaF.setPower(0);
        motorEsquerdaF.setPower(0);
        motorDireitaT.setPower(0);
        motorEsquerdaT.setPower(0);
    }

    // Controle do shooter

    private void atirar() {

        shooterA.setPower(0.7);
        shooterB.setPower(0.7);
    }

    private void parar() {

        shooterA.setPower(0);
        shooterB.setPower(0);
    }
}

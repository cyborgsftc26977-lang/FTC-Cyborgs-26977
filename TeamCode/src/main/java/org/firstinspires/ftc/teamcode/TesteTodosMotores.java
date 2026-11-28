package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Teste Todos os Motores")
public class TesteTodosMotores extends LinearOpMode {

    private DcMotor motorEsquerdaF;
    private DcMotor motorEsquerdaT;
    private DcMotor motorDireitaF;
    private DcMotor motorDireitaT;

    @Override
    public void runOpMode() {

        motorEsquerdaF = hardwareMap.get(DcMotor.class, "motorEsquerdaF");
        motorEsquerdaT = hardwareMap.get(DcMotor.class, "motorEsquerdaT");
        motorDireitaF = hardwareMap.get(DcMotor.class, "motorDireitaF");
        motorDireitaT = hardwareMap.get(DcMotor.class, "motorDireitaT");

        waitForStart();

        while (opModeIsActive()) {

            double velocidade = -gamepad1.left_stick_y;

            motorEsquerdaF.setPower(velocidade);
            motorEsquerdaT.setPower(velocidade);
            motorDireitaF.setPower(velocidade);
            motorDireitaT.setPower(velocidade);

            telemetry.addData("Velocidade", velocidade);
            telemetry.update();
        }
    }
}
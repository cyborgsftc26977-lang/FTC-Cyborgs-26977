package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.subsystems.subsistemaOuttakePID;

@Autonomous(name = "Autoteste2")
public class Teste2tiro extends LinearOpMode {

    private DcMotor motorEsquerdaF;
    private DcMotor motorEsquerdaT;
    private DcMotor motorDireitaF;
    private DcMotor motorDireitaT;

    private DcMotor intake;

    private subsistemaOuttakePID outtakePID;

    @Override
    public void runOpMode() {

        motorEsquerdaF = hardwareMap.get(DcMotor.class, "motorEsquerdaF");
        motorEsquerdaT = hardwareMap.get(DcMotor.class, "motorEsquerdaT");
        motorDireitaF = hardwareMap.get(DcMotor.class, "motorDireitaF");
        motorDireitaT = hardwareMap.get(DcMotor.class, "motorDireitaT");

        intake = hardwareMap.get(DcMotor.class, "intake");

        outtakePID = new subsistemaOuttakePID(hardwareMap);

        motorEsquerdaF.setDirection(DcMotor.Direction.FORWARD);
        motorEsquerdaT.setDirection(DcMotor.Direction.REVERSE);

        motorDireitaF.setDirection(DcMotor.Direction.REVERSE);
        motorDireitaT.setDirection(DcMotor.Direction.REVERSE);

        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        motorEsquerdaF.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorEsquerdaT.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorDireitaF.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorDireitaT.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        waitForStart();

        if (isStopRequested()) return;

        // Liga o shooter
        outtakePID.atirar();

        long inicio = System.currentTimeMillis();
        while (opModeIsActive() &&
                System.currentTimeMillis() - inicio < 3000) {
            outtakePID.atualizar();
        }

        // Dispara primeira peça
        intake.setPower(0.8);
        sleep(200);
        intake.setPower(0);

        sleep(1000);

        // Dispara segunda peça
        intake.setPower(1.0);
        sleep(700);
        intake.setPower(0);

        // Desliga shooter
        outtakePID.parar();

        // Movimentação 1
        frente(100,0.5);
        girarE(400);
        intake.setPower(1);
        sleep(100);
        frente(700,0.5);
        tras(700,0.5);
        girarD(400);
        outtakePID.atirar();

        while (opModeIsActive() &&
                System.currentTimeMillis() - inicio < 3000) {
            outtakePID.atualizar();
        }




        // Movimentação 2
        frente(100, 0.5);
        tras(400, 0.5);
        frente(500, 0.5);
        esquerda(1000, 0.5);
        frente(1700, 0.5);
        esquerda(1000, 0.5);

        pararMotores();
    }

    public void tras(long tempo, double forca) {
        motorDireitaF.setPower(-forca);
        motorEsquerdaF.setPower(-forca);
        motorDireitaT.setPower(-forca);
        motorEsquerdaT.setPower(-forca);

        sleep(tempo);

        pararMotores();
    }

    public void frente(long tempo, double forca) {
        motorDireitaF.setPower(forca);
        motorEsquerdaF.setPower(forca);
        motorDireitaT.setPower(forca);
        motorEsquerdaT.setPower(forca);

        sleep(tempo);

        pararMotores();
    }

    public void esquerda(long tempo, double forca) {
        motorDireitaF.setPower(forca);
        motorEsquerdaF.setPower(-forca);
        motorDireitaT.setPower(-forca);
        motorEsquerdaT.setPower(forca);

        sleep(tempo);

        pararMotores();
    }

    public void direita(long tempo, double forca) {
        motorDireitaF.setPower(-forca);
        motorEsquerdaF.setPower(forca);
        motorDireitaT.setPower(forca);
        motorEsquerdaT.setPower(-forca);

        sleep(tempo);

        pararMotores();
    }

    public void girarE(long tempo) {
        motorDireitaF.setPower(1);
        motorDireitaT.setPower(1);

        motorEsquerdaF.setPower(-1);
        motorEsquerdaT.setPower(-1);

        sleep(tempo);

        pararMotores();
    }

    public void girarD(long tempo) {
        motorDireitaF.setPower(-1);
        motorDireitaT.setPower(-1);

        motorEsquerdaF.setPower(1);
        motorEsquerdaT.setPower(1);

        sleep(tempo);

        pararMotores();
    }

    private void pararMotores() {
        motorDireitaF.setPower(0);
        motorEsquerdaF.setPower(0);
        motorDireitaT.setPower(0);
        motorEsquerdaT.setPower(0);
    }
}
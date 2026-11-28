package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.subsystems.subsistemaOuttakePID;

@Autonomous(name = "AutoAsimov")
public class AutoAsimov extends LinearOpMode {

    private DcMotor motorEsquerdaF;
    private DcMotor motorEsquerdaT;
    private DcMotor motorDireitaF;
    private DcMotor motorDireitaT;

    private DcMotor intake;
    private Servo travaDoShooter;
    private DcMotor shooterA;
    private DcMotor shooterB;

    private subsistemaOuttakePID outtakePID;

    @Override
    public void runOpMode() {

        motorEsquerdaF = hardwareMap.get(DcMotor.class, "motorEsquerdaF");
        motorEsquerdaT = hardwareMap.get(DcMotor.class, "motorEsquerdaT");
        motorDireitaF = hardwareMap.get(DcMotor.class, "motorDireitaF");
        motorDireitaT = hardwareMap.get(DcMotor.class, "motorDireitaT");

        intake = hardwareMap.get(DcMotor.class, "intake");
        travaDoShooter = hardwareMap.get(Servo.class,"travaDoShooter");

        outtakePID = new subsistemaOuttakePID(hardwareMap);
        shooterA = hardwareMap.get(DcMotor.class,"shooterA");
        shooterB = hardwareMap.get(DcMotor.class,"shooterB");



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

        atirar();

        sleep(1000);


        // Coleta o garden

        travaDoShooter.setPosition(1);
        sleep(20000);
        direita(700,0.7);
        sleep(1000);
        intake.setPower(0.7);
        sleep(300);
        intake.setPower(0);
        sleep(500);
        travaDoShooter.setPosition(0);
        sleep(200);
        intake.setPower(1);
        intake.setPower(0);

        // Atira
        travaDoShooter.setPosition(0);
        intake.setPower(1);
        sleep(750);
        intake.setPower(0);

        // Estaciona
        frente(500, 0.5);
        esquerda(1700, 0.5);
        direita(250,0.5);
        frente(1800,0.5);
        esquerda(1000,0.5);



        parar();
        pararMotores();


    }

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

    private void pararMotores() {
        motorDireitaF.setPower(0);
        motorEsquerdaF.setPower(0);
        motorDireitaT.setPower(0);
        motorEsquerdaT.setPower(0);


    }

    private void atirar(){
        shooterA.setPower(0.68);
        shooterB.setPower(0.68);

    }

    private void parar(){
        shooterA.setPower(0);
        shooterB.setPower(0);

    }


}
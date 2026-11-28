package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

// Diagnóstico: o robô NÃO se mexe. Mostra tudo que ajuda a achar o problema.
// Botões do gamepad 1: A = decimation 1 (alcance máximo, mais lento)
//                      B = decimation 2
//                      X = decimation 3 (padrão, mais rápido, menor alcance)
@TeleOp(name = "Diagnostico AprilTag", group = "Teste")
public class DiagnosticoAprilTag extends LinearOpMode {

    @Override
    public void runOpMode() {
        AprilTagProcessor aprilTag = AprilTagProcessor.easyCreateWithDefaults();

        VisionPortal portal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), aprilTag);

        int decimation = 3;

        telemetry.addLine("Pronto. Aperte START e aponte para a tag.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            if (gamepad1.a) { decimation = 1; aprilTag.setDecimation(1); }
            if (gamepad1.b) { decimation = 2; aprilTag.setDecimation(2); }
            if (gamepad1.x) { decimation = 3; aprilTag.setDecimation(3); }

            // 1) A câmera está funcionando?
            telemetry.addData("Estado da câmera", portal.getCameraState());
            telemetry.addData("FPS", "%.1f", portal.getFps());
            telemetry.addData("Decimation", decimation);

            // 2) O que ela está detectando?
            int total = aprilTag.getDetections().size();
            telemetry.addData("Tags vistas", total);

            for (AprilTagDetection d : aprilTag.getDetections()) {
                if (d instanceof AprilTagSingleDetection) {
                    AprilTagSingleDetection tag = (AprilTagSingleDetection) d;

                    telemetry.addLine(String.format("ID %d | na biblioteca: %s | centro (%.0f, %.0f) px",
                            tag.id,
                            (tag.metadata != null) ? "sim" : "NAO",
                            tag.center.x, tag.center.y));

                    if (tag.metadata != null) {
                        telemetry.addLine(String.format("   distância %.1f pol", d.ftcPose.range));
                    }
                }
            }

            // 3) É isso que o autônomo usa para decidir: viu QUALQUER tag?
            telemetry.addData("Viu alguma tag?", total > 0 ? "SIM" : "NAO");

            telemetry.update();
            sleep(20);
        }

        portal.close();
    }
}
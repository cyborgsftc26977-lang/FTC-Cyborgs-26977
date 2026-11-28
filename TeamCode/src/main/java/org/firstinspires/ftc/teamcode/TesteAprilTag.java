package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

// Teste simples: o robô NÃO se mexe, só mostra o que a câmera enxerga
@TeleOp(name = "Teste AprilTag", group = "Teste")
public class TesteAprilTag extends LinearOpMode {

    @Override
    public void runOpMode() {
        AprilTagProcessor aprilTag = AprilTagProcessor.easyCreateWithDefaults();

        VisionPortal portal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), aprilTag);

        telemetry.addLine("Pronto. Aperte START e aponte a webcam para a tag.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addData("Tags vistas", aprilTag.getDetections().size());

            for (AprilTagDetection d : aprilTag.getDetections()) {
                if (d instanceof AprilTagSingleDetection) {
                    AprilTagSingleDetection tag = (AprilTagSingleDetection) d;
                    telemetry.addData("ID da tag", tag.id);
                    if (tag.metadata != null) {
                        telemetry.addData("Distância (pol)", "%.1f", d.ftcPose.range);
                    }
                }
            }

            telemetry.update();
            sleep(20);
        }

        portal.close();
    }
}

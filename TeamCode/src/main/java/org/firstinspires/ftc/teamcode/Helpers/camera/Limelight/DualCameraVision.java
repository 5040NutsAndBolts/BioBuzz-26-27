package org.firstinspires.ftc.teamcode.Helpers.camera.Limelight;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Helpers.camera.Color.ColorLocate;
import org.firstinspires.ftc.teamcode.Helpers.camera.Color.colorDetectionPipeline;

@TeleOp(name = "Limelight 3A Dual Pipeline")
public class DualCameraVision extends LinearOpMode {

    Limelight3A limelight;
    ColorLocate colorLocate;

    @Override
    public void runOpMode() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();

        FtcDashboard.getInstance().startCameraStream(colorLocate.cameraStreamProcessor, 60);

        waitForStart();

        while (opModeIsActive()) {

            LLResult result = limelight.getLatestResult();
            if (result != null && result.isValid()) {
                telemetry.addData("Pipeline", result.getPipelineIndex());
                telemetry.addData("tx", result.getTx());
                telemetry.addData("ty", result.getTy());
                telemetry.addData("ta", result.getTa());

                if (!result.getFiducialResults().isEmpty()) {
                    telemetry.addData("Tag ID", result.getFiducialResults().get(0).getFiducialId());
                }
            } else {
                telemetry.addData("Target", "None");
            }
            telemetry.addData("Status", "Running Color Pipeline!");
            telemetry.addData("Rect Width", colorDetectionPipeline.width);
            telemetry.addData("Rect Height", colorDetectionPipeline.height);
            telemetry.update();
        }

        limelight.stop();
    }
}

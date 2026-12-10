package org.firstinspires.ftc.teamcode.OpModes.Auto;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Helpers.MoveToPosition;
import org.firstinspires.ftc.teamcode.Mechanism.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanism.FlowerMechanism;
import org.firstinspires.ftc.teamcode.Mechanism.Flywheel;
import org.firstinspires.ftc.teamcode.Mechanism.Intake;

@Autonomous(name="HiveSideDown", group="Autonomous")
public class HiveDownAuto extends OpMode {
    private Drivetrain dt;
    private Flywheel flywheel;
    private MoveToPosition motionController;
    private FlowerMechanism flower;
    private MoveToPosition.Pose currentTarget;
    private Intake i;
    private double[] errThreshold = {
            1, 1, 0.02 //cm,cm,radians
    };
    private double[] maxVel = {
            0.6,0.6,0.35
    };

    ElapsedTime timer;

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        dt = new Drivetrain(hardwareMap);
        dt.odo.reset();
        motionController = new MoveToPosition();
        flower = new FlowerMechanism(hardwareMap);
        i = new Intake(hardwareMap);
        flywheel = new Flywheel(hardwareMap);

        motionController.dt = dt;

        timer = new ElapsedTime();
        telemetry.addData("step", step);
        telemetry.addData("Flywheel rpm", flywheel.getFlywheelRPM());
        flower.undeploy();
    }
    private String step = "Shooting Start Move";

    private void setStep(String next) {
        step = next;
        timer.reset();
    }

    @Override
    public void start() {
        timer.reset();   // replaces the timerReset hack; starts timing when Play is pressed
    }
    private double flywheelTarget = 0;
    @Override
    public void loop() {
        dt.updateOdo();


        if (flywheelTarget > 0)
            flywheel.setFlywheelRPM(flywheelTarget);

        switch (step) {
            case "Shooting Start Move":
                motionController.start(new MoveToPosition.Pose(40, 0, -0.65), errThreshold, maxVel);
                setStep("Shooting Moving");
                break;

            case "Shooting Moving":
                motionController.update();
                if (timer.seconds() > 1.0) {
                    dt.fieldOrientedDrive(0, 0, 0);
                    setStep("Spin Up");
                }
                break;
            case "Spin Up":
                flywheelTarget = 3250;
                setStep("Wait For Flywheel");
                break;

            case "Wait For Flywheel":
                // wait for time OR for the flywheel to reach speed
                if (timer.seconds() > 2.5 || flywheel.getFlywheelRPM() >= 3220) {
                    i.runIInTIn();
                    setStep("Shooting");
                }
                break;

            case "Shooting":
                if (timer.seconds() > 6.5) {
                    flywheel.setFlywheelRPM(0);
                    flywheelTarget = 0;
                    flywheel.flywheelMotor.setPower(0);
                    i.CEASEALLINTAKING();
                    setStep("Start Move");
                }
                break;

            case "Start Move":
                motionController.start(new MoveToPosition.Pose(220, 70, 0), errThreshold, maxVel);
                setStep("Moving");
                break;

            case "Moving":
                motionController.update();
                break;

            case "End":
                break;
        }

        telemetry.addData("step", step);
        telemetry.addData("Flywheel rpm", flywheel.getFlywheelRPM());
        telemetry.addData("Timer", timer.seconds());
        telemetry.addLine(dt.toString());
        telemetry.update();
    }

}



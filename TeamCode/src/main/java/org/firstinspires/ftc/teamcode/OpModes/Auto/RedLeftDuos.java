package org.firstinspires.ftc.teamcode.OpModes.Auto;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Helpers.MoveToPosition;
import org.firstinspires.ftc.teamcode.Mechanism.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanism.Flywheel;
import org.firstinspires.ftc.teamcode.Mechanism.Intake;

@Autonomous(name="RedLeftDuos", group="Autonomous")
public class RedLeftDuos extends OpMode {
    private Drivetrain dt;
    private Flywheel flywheel;
    private MoveToPosition motionController;
    private MoveToPosition.Pose currentTarget;
    private Intake i;
    private double[] errThreshold = {
            1.5, 1.5, 0.05 //cm,cm,radians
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

        i = new Intake(hardwareMap);
        flywheel = new Flywheel(hardwareMap);

        motionController.dt = dt;

        timer = new ElapsedTime();
    }
    private String step = "Spin Up";

    private void setStep(String next) {
        step = next;
        timer.reset();
    }

    @Override
    public void start() {
        timer.reset();   // replaces the timerReset hack; starts timing when Play is pressed
    }

    @Override
    public void loop() {
        dt.updateOdo();

        switch (step) {
            case "Spin Up":
                flywheel.setFlywheelRPM(2850);
                setStep("Wait For Flywheel");
                break;

            case "Wait For Flywheel":
                // wait for time OR for the flywheel to reach speed
                if (timer.seconds() > 2 || flywheel.getFlywheelRPM() > 2800) {
                    i.runIInTIn();
                    setStep("Shooting");
                }
                break;

            case "Shooting":
                if (timer.seconds() > 6) {
                    flywheel.setFlywheelRPM(0);
                    flywheel.flywheelMotor.setPower(0);
                    i.CEASEALLINTAKING();
                    setStep("Start Move");
                }
                break;

            case "Start Move":
                motionController.start(new MoveToPosition.Pose(215, 120, 0), errThreshold, maxVel);
                setStep("Moving");
                break;

            case "Moving":
                motionController.update();
                // if your MoveToPosition has an isFinished()/atTarget() method, use it here:
                // if (motionController.isFinished()) setStep("End");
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



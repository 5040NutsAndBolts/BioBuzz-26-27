/*
CHRISTIAN THIS IS A NOTE TO SELF, BEFORE YOU DO ANYTHING RASH
THIS IS THE HIVE DOWN AUTO NOT HIVE UP
PLEASE DO NOT WASTE ANOTHER HALF HOUR WONDERING WHY CODE ISN'T BEING UPDATED
 */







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

@Autonomous(name="HiveDown", group="Autonomous")
public class HiveDownAuto extends OpMode {
    private Drivetrain dt;
    private Flywheel flywheel;
    private MoveToPosition motionController;
    private FlowerMechanism flower;
    private MoveToPosition.Pose currentTarget;
    private Intake i;
    private double[] errThreshold = {
            1, 1, 0.01 //cm,cm,radians
    };
    private double[] maxVel = {
            0.6,0.6,0.2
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
                motionController.start(new MoveToPosition.Pose(40, -50, 0), errThreshold, maxVel);
                setStep("Shooting Moving");
                break;

            case "Shooting Moving":
                motionController.update();
                if (timer.seconds() > 2.0) {
                    dt.fieldOrientedDrive(0, 0, 0);
                    setStep("Spin Up");
                }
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



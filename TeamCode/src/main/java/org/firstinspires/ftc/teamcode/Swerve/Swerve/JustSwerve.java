package org.firstinspires.ftc.teamcode.Swerve.Swerve;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name="JustSwerve", group="Teleop")
public class JustSwerve extends OpMode {
    private SwerveDT dt;

    @Override
    public void init() {
        dt = new SwerveDT(hardwareMap);
        dt.motorA[0].resetDeviceConfigurationForOpMode();
        dt.motorA[1].resetDeviceConfigurationForOpMode();
        dt.motorB[0].resetDeviceConfigurationForOpMode();
        dt.motorB[1].resetDeviceConfigurationForOpMode();

    }

    //fl port 2 fr port 3 bl port 0 br port 1
    @Override
    public void loop() {
        dt.sRobotOrientedDrive(gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        telemetry.addLine(dt.toString());

        telemetry.addData("AngleRight", "%.4f rad", dt.readAbsoluteAngle(dt.steerEncoder[1],dt.ZERO_OFFSET[1]));

        telemetry.addData("AngleLeft", "%.4f rad", dt.readAbsoluteAngle(dt.steerEncoder[0],dt.ZERO_OFFSET[0]));

        telemetry.addData("L Target Angle", "%.4f", dt.testValues[0]);
        telemetry.addData("L Target Speed", "%.4f", dt.testValues[1]);
        telemetry.addData("L Target X", "%.4f", dt.testValues[2]);
        telemetry.addData("L Target Y", "%.4f", dt.testValues[3]);
        telemetry.addData("L Angle Error", "%.4f", dt.testValues[4]);
        telemetry.addData("R Target Angle", "%.4f", dt.testValues[5]);
        telemetry.addData("R Target Speed", "%.4f", dt.testValues[6]);
        telemetry.addData("R Target X", "%.4f", dt.testValues[7]);
        telemetry.addData("R Target Y", "%.4f", dt.testValues[8]);
        telemetry.addData("R Angle Error", "%.4f", dt.testValues[9]);
        telemetry.addData("encL V / max", "%.3f / %.3f", dt.steerEncoder[0].getVoltage(), dt.steerEncoder[0].getMaxVoltage()); //0.660 offset
        telemetry.addData("encR V / max", "%.3f / %.3f", dt.steerEncoder[1].getVoltage(), dt.steerEncoder[1].getMaxVoltage()); //0.999 offset
        telemetry.addData("Mod1A:",dt.motorA[0].getVelocity());
        telemetry.addData("Mod1B:",dt.motorB[0].getVelocity());
        telemetry.addData("Mod2A:",dt.motorA[1].getVelocity());
        telemetry.addData("Mod2B:",dt.motorB[1].getVelocity());
        telemetry.update();
    }
}


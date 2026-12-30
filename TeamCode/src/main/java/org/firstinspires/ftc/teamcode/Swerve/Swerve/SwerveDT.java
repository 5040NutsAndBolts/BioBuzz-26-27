package org.firstinspires.ftc.teamcode.Swerve.Swerve;

import static androidx.core.math.MathUtils.clamp;

import androidx.annotation.NonNull;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import com.qualcomm.robotcore.hardware.VoltageSensor;
public class SwerveDT {
    private final double[] moduleX = {0,0}; //assign the positions of the modules
    private final double[] moduleY = {1,-1}; //assign the positions of the modules
    public final DcMotorEx[] motorA = new DcMotorEx[2];
    public final DcMotorEx[] motorB = new DcMotorEx[2];
    public final VoltageSensor voltageSensor;
    public AnalogInput[] steerEncoder = new AnalogInput[2];
    public double[] testValues = new double[25];
    public double[] ZERO_OFFSET = {0.99,0.0}; // in units for radians, so 90 deg would be ~3.14
    private final double[] DRIVE_SIGN = {1, -1};

    public SwerveDT(@NonNull HardwareMap hardwareMap){
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");

        motorA[0] = hardwareMap.get(DcMotorEx.class, "LeftTop");
        motorB[0] = hardwareMap.get(DcMotorEx.class, "LeftBot");
        motorA[1] = hardwareMap.get(DcMotorEx.class, "RightTop");
        motorB[1] = hardwareMap.get(DcMotorEx.class, "RightBot");

        motorA[0].setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorA[1].setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorB[0].setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorB[1].setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        steerEncoder[0] = hardwareMap.get(AnalogInput.class, "steeringEncoder1");
        steerEncoder[1] = hardwareMap.get(AnalogInput.class, "steeringEncoder2");

        for (DcMotor m : motorA) m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        for (DcMotor m : motorB) m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void sRobotOrientedDrive(double forward, double sideways, double rotation){
        for (int i = 0; i < 2; i++) {
            double mvx = forward + rotation * moduleY[i];
            double mvy = sideways - rotation * moduleX[i];
            double targetAngle = Math.atan2(mvy,mvx);
            double targetSpeed = Math.hypot(mvx,mvy);
            double azSign = (i == 0) ? 1 : -1;

            // Stick released: go home to angle 0
            boolean idle = targetSpeed < 0.05;
            if (idle) {
                targetAngle = 0;
                targetSpeed = 0;
            }

            double currentAngle = azSign * readAbsoluteAngle(steerEncoder[i], ZERO_OFFSET[i]);
            double angleError = -azSign * wrapAngle(targetAngle - currentAngle);

            if (!idle && Math.abs(angleError) > Math.PI / 2) {
                angleError = wrapAngle(angleError + Math.PI);
                targetSpeed = -targetSpeed;
            }

            double turnAmt = 1;
            double steerCmd = clamp(angleError * turnAmt, -1, 1);
            double driveCmd = DRIVE_SIGN[i] * clamp(targetSpeed, -1, 1);



            double vA = driveCmd + steerCmd;
            double vB = -driveCmd + steerCmd;

            double totalPower = Math.max(Math.abs(vA), Math.abs(vB)); //code clamps both values equally
            double maxPower = 0.8;
            if (totalPower > maxPower) {
                vA = (vA / totalPower) * maxPower;
                vB = (vB / totalPower) * maxPower;
            }
            motorA[i].setPower(vA);
            motorB[i].setPower(vB);

            // test values only show for right pod, not left
            if(i == 0) {
                testValues[0] = targetAngle;
                testValues[1] = targetSpeed;
                testValues[2] = mvx;
                testValues[3] = mvy;
                testValues[4] = angleError;
            }
            else {
                testValues[5] = targetAngle;
                testValues[6] = targetSpeed;
                testValues[7] = mvx;
                testValues[8] = mvy;
                testValues[9] = angleError;

            }
        }

    }
    public double readAbsoluteAngle(AnalogInput enc, double offset) {
        double voltage = enc.getVoltage();
        double maxVoltage = 1;
        double angle = (voltage / maxVoltage) * 2 * Math.PI; //maps to [0, 2pi]
        return wrapAngle(angle - offset); //wraps so that it ends up -pi to +pi
    }
    double wrapAngle(double a) {

        return Math.atan2(Math.sin(a), Math.cos(a)); //clamps between -pi and +pi

    }






}

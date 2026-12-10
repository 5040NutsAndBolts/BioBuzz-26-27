package org.firstinspires.ftc.teamcode.Mechanism;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Helpers.PID;

import java.util.function.Supplier;

public class Flywheel {
    public DcMotorEx flywheelMotor;
    PID flywheelPID;
    private static VoltageSensor battery;
    Supplier<Double> flywheelSupplier = () -> (flywheelMotor.getVelocity() * 60.0) / 28.0;//*60/28 is the conversion factor for ticks/sec to rpm
    public static double kV = 0.00025;  // power per RPM
    public static double kS = 0.0;      // static friction power
    private static final double NOMINAL_VOLTAGE = 12.0;
    public Flywheel(HardwareMap hardwareMap) {
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "Flywheel");
        battery = hardwareMap.voltageSensor.iterator().next();
        flywheelPID = new PID(0.0005,2e-4,0,0.1,flywheelSupplier);
        flywheelMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }


    public void setFlywheelRPM(double rpm) {
        flywheelPID.setTarget(rpm);
        double ff = (rpm > 0) ? kS + kV * rpm : 0;
        ff *= NOMINAL_VOLTAGE / battery.getVoltage(); // compensate for battery sag

        double power = ff + flywheelPID.autoControl();
        flywheelMotor.setPower(
                Math.max(-1.0, Math.min(1.0, power)));
    }

    public double getFlywheelPosition(){
        return flywheelMotor.getCurrentPosition();
    }
    public double getFlywheelRPM(){
        return flywheelSupplier.get();
    }
    public double getMotorOutput(){
        return flywheelPID.currentOutput;
    }
    public void resetFlywheelPID(){
        flywheelPID.reset();
    }

}

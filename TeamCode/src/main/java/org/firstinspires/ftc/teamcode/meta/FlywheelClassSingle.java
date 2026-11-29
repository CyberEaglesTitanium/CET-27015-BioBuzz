package org.firstinspires.ftc.teamcode.meta;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class FlywheelClassSingle {
    private DcMotorEx shoot2;

    private double CPM = 28;

    private double kV = 0.000171, kS = 0.04349, kP = 0.00051;

    public void init(HardwareMap hardwareMap) {
        shoot2 = hardwareMap.get(DcMotorEx.class, "shootMotor2");

        shoot2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shoot2.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void setPower(double motorPwr) {
        shoot2.setPower(motorPwr);
    }

    public void stopMotor() {
        shoot2.setPower(0);
    }

    public void setRPM(double speed) {
        double error = speed - getRPMMotor2();
        double ff = (kV * speed) + kS;
        double fb = error * kP;
        double power = ff + fb;

        setPower(power);

    }

    public double getTPSMotor2() {
        return shoot2.getVelocity();
    }

    public double getRPMMotor2() {
        return (getTPSMotor2() /  CPM) * 60;
    }
}

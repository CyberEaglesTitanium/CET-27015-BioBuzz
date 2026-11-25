package org.firstinspires.ftc.teamcode.meta.tuning;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.meta.FlywheelClass;

@TeleOp(name = "Shooter Tuning - kP")
public class kPShooterTuning extends OpMode {
    FlywheelClass shooter = new FlywheelClass();

    public static double kV = 0.000171;
    public double kS = 0.04349;
    public double kP = 0.0;
    public double goalRPM = 3000;

    double[] incr = {
            0.000001,
            0.00001,
            0.0001,
            0.001,
            0.01
    };

    int incrIndex = 2;

    @Override
    public void init() {
        shooter.init(hardwareMap);
    }

    @Override
    public void loop() {
        if (gamepad1.dpadUpWasPressed() && incrIndex < 5) {
            incrIndex++;
        } else if (gamepad1.dpadDownWasPressed() && incrIndex > 0) {
            incrIndex--;
        }

        double currStep = incr[incrIndex];

        if (gamepad1.yWasPressed()) {
            kP += currStep;
        } else if (gamepad1.aWasPressed()) {
            kP -= currStep;
        }

        if (gamepad1.b) {
            goalRPM = 3500;
        } else if (gamepad1.right_bumper) {
            goalRPM = 3000;
        } else if (gamepad1.left_bumper) {
            goalRPM = 2500;
        }

        double ff = (kV * goalRPM) + kS;
        double error = goalRPM - shooter.getRPMMotor2();
        double fb = error * kP;
        shooter.setPower(ff + fb);

        telemetry.addData("Current Increment", "%.7f", currStep);
        telemetry.addData("kP", "%.7f", kP);
        telemetry.addData("Error", error);
        telemetry.addData("RPM (Motor 1)", shooter.getRPMMotor1());
        telemetry.addData("TPS (Motor 1)", shooter.getTPSMotor1());
        telemetry.addData("RPM (Motor 2)", shooter.getRPMMotor2());
        telemetry.addData("TPS (Motor 2)", shooter.getTPSMotor2());
        telemetry.update();
    }
}
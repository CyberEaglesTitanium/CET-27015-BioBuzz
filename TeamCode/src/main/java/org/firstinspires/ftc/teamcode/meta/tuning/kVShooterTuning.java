package org.firstinspires.ftc.teamcode.meta.tuning;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.meta.FlywheelClass;

@TeleOp(name = "Shooter Tuning - kV")
public class kVShooterTuning extends OpMode {
    FlywheelClass shooter = new FlywheelClass();

    public static double kV = 0.01;
    public double kS = 0.04349;
    public double goalRPM = 3000;

    double[] incr = {
            0.000001,
            0.00001,
            0.0001,
            0.001,
            0.01
    };

    int incrIndex = 4;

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
            kV += currStep;
        } else if (gamepad1.aWasPressed()) {
            kV -= currStep;
        }

        if (gamepad1.b) {
            goalRPM = 3500;
        } else if (gamepad1.right_bumper) {
            goalRPM = 3000;
        } else if (gamepad1.left_bumper) {
            goalRPM = 2500;
        }

        double power = (kV * goalRPM) + kS;
        shooter.setPower(power);

        telemetry.addData("Current Increment", "%.7f", currStep);
        telemetry.addData("kV", "%.7f", kV);
        telemetry.addData("RPM (Motor 1)", shooter.getRPMMotor1());
        telemetry.addData("TPS (Motor 1)", shooter.getTPSMotor1());
        telemetry.addData("RPM (Motor 2)", shooter.getRPMMotor2());
        telemetry.addData("TPS (Motor 2)", shooter.getTPSMotor2());
        telemetry.update();
    }
}

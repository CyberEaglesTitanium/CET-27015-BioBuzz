package org.firstinspires.ftc.teamcode.meta.tuning;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.meta.FlywheelClass;

@TeleOp(name = "Shooter Tuning - kS")
public class kSShooterTuning extends OpMode {
    FlywheelClass shooter = new FlywheelClass();

    public static double kS = 0;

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
        if (gamepad1.dpadUpWasPressed() && incrIndex < 4) {
            incrIndex++;
        } else if (gamepad1.dpadDownWasPressed() && incrIndex > 1) {
            incrIndex--;
        }

        double currStep = incr[incrIndex];

        if (gamepad1.yWasPressed()) {
            kS += currStep;
        } else if (gamepad1.aWasPressed()) {
            kS -= currStep;
        }

        shooter.setPower(kS);

        telemetry.addData("Current Increment", "%.6f", currStep);
        telemetry.addData("kS", "%.6f", kS);
        telemetry.addData("RPM (Motor 1)", shooter.getRPMMotor1());
        telemetry.addData("TPS (Motor 1)", shooter.getTPSMotor1());
        telemetry.addData("RPM (Motor 2)", shooter.getRPMMotor2());
        telemetry.addData("TPS (Motor 2)", shooter.getTPSMotor2());
        telemetry.update();
    }
}

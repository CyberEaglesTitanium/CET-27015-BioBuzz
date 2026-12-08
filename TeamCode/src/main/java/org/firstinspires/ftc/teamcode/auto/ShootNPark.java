package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.meta.FlywheelClass;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Shoot!!")
public class ShootNPark extends OpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(36, 9, 0);
    private final Pose path1 = poseFactory.of(32, 18, 49);
    private final Pose point2Start = poseFactory.of(32, 18, 49);
    private final Pose point2 = poseFactory.of(14, 90, 0);
    private final Pose point2Control1 = poseFactory.of(19, 33, 0);

    // motors
    FlywheelClass shooter = new FlywheelClass();
    int rpm = 0;
    boolean stop = true;
    public Servo shooterServo;

    public DcMotor turretTransfer;

    public DcMotorEx intakeMotor;

    // servos
    public Servo flowerRamp1;

    // the timer!!
    private Timer commandTimer = new Timer();

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    Command launch = sequential(
            instant(() -> {
                flowerRamp1.setPosition(0.1155);
            }),
            waitMs(1000),
            sequential(
                    instant(() -> {
                        stop = false;
                        rpm = 3200;
                    }),
                    waitMs(2000),
                    instant(() -> {
                        turretTransfer.setPower(1);
                    }),
                    waitMs(500),
                    instant(() -> {
                        intakeMotor.setPower(1);
                    }),
                    waitMs(2200),
                    instant(() -> {
                            stop = true;
                            rpm = 0;
                            intakeMotor.setPower(0);
                            turretTransfer.setPower(0);
                    })
            ),
            waitMs(200),
            instant(() -> {
                flowerRamp1.setPosition(0.5);
            })
    );

    Command polRamp = instant(() -> shooterServo.setPosition(0.53));
    Command nectRamp = instant(() -> shooterServo.setPosition(0));

    private Command routine() {
        return sequential(
                follow(follower, path1()),
                polRamp,
                launch,
    //            nectRamp,
                parallel(
                        follow(follower, path2())
                )
        );
    }

    @Override
    public void init() {
        shooter.init(hardwareMap);
        shooterServo = hardwareMap.get(Servo.class, "shooterServo");
        shooterServo.setDirection(Servo.Direction.REVERSE);

        turretTransfer = hardwareMap.get(DcMotor.class, "turretTransfer");
        turretTransfer.setDirection(DcMotorSimple.Direction.REVERSE);

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        flowerRamp1 = hardwareMap.get(Servo.class, "flowerRamp1");

        Scheduler.reset();

        follower = Constants.createFollower(hardwareMap);
        follower.setPose(start); // to heck with your NullPointerException
    }

    @Override
    public void start() {
        schedule(routine());
    }

    @Override
    public void loop() {
        if (!stop) {
            shooter.setRPM(rpm);
        } else {
            shooter.stopMotor();
        }

        follower.update();
        Scheduler.execute();
    }
}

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

@Autonomous(name = "Shoot!! Twice!!!")
public class TwoTipShoot extends OpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // motors
    FlywheelClass shooter = new FlywheelClass();
    int rpm = 0;
    boolean stop = true;
    public Servo shooterServo;

    public DcMotor turretTransfer;

    public DcMotorEx intakeMotor;

    // servos
    public Servo flowerRamp1;

    private final Pose start = poseFactory.of(56, 9, 90);
    private final Pose path1 = poseFactory.of(56, 9, 90);
    private final Pose point2 = poseFactory.of(9.5, 10.5, -95);
    private final Pose point2Control1 = poseFactory.of(59.4574, 36.1096, 0);
    private final Pose point2Control2 = poseFactory.of(17.502, 31.8192, 0);
    private final Pose point2Control3 = poseFactory.of(9.4, 27.5035, 0);
    private final Pose point3 = poseFactory.of(33.6131, 124.7137, -55);
    private final Pose point3Control1 = poseFactory.of(7.7999, 38.6809, 0);
    private final Pose point3Control2 = poseFactory.of(37.9219, 51.8774, 0);
    private final Pose point3Control3 = poseFactory.of(12.901, 116.2239, 0);
    private final Pose point3Control4 = poseFactory.of(53.0011, 104.8092, 0);
    private final Pose point4 = poseFactory.of(46.8204, 129.5, 90);
    private final Pose point4Control1 = poseFactory.of(47.3952, 109.922, 0);
    private final Pose point5Start = poseFactory.of(46.8204, 130.9024, 90);
    private final Pose point5 = poseFactory.of(33.5544, 124.2155, 305);
    private final Pose point5Control1 = poseFactory.of(46.8029, 110.3566, 0);
    private final Pose point6 = poseFactory.of(15, 119, 305);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2Control2, point2Control3, point2).tangent();
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3Control2, point3Control3, point3Control4, point3).reverseTangent();
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).tangent();
    }

    public Path path5() {
        return Paths.curve(point5Start, point5Control1, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).constant(point6);
    }

    Command launch = sequential(
            instant(() -> {
                flowerRamp1.setPosition(0.1155);
            }),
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
                    waitMs(2000),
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

    Command launchDown = sequential(
            instant(() -> {
                flowerRamp1.setPosition(0.1155);
            }),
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
                    waitMs(2000),
                    instant(() -> {
                        stop = true;
                        rpm = 0;
                        intakeMotor.setPower(0);
                        turretTransfer.setPower(0);
                    })
            )
    );

    Command polRamp = instant(() -> shooterServo.setPosition(1));
    Command nectRamp = instant(() -> shooterServo.setPosition(0));
    Command intakeOn = instant(() -> intakeMotor.setPower(1));
    Command intakeOff = instant(() -> intakeMotor.setPower(0));

    private Command routine() {
        return sequential(
                polRamp,
                launch,
    //            nectRamp,
                parallel(
                        follow(follower, path2()),
                        intakeOn
                ),
                waitMs(1000),
                intakeOff,
                follow(follower, path3()),
                launchDown,
                parallel(
                        follow(follower, path4()),
                        intakeOn
                ),
                waitMs(1500),
                follow(follower, path5()),
                launch,
                follow(follower, path6())

                //follow(follower, path7())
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

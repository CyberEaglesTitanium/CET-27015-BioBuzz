package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Measurement And Botany")
public class GardenMeasure extends OpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(36, 8.75, 0);
    private final Pose path1 = poseFactory.of(30, 12, 50);
    private final Pose point2 = poseFactory.of(36, 24, 180);
    private final Pose point3 = poseFactory.of(30, 8.75, 180);
    private final Pose point4 = poseFactory.of(9, 8.75, 180);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).linear(path1, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).linear(point2, point3);
    }

    public Path path4(){
        return Paths.line(point3, point4).linear(point3, point4);
    }

    private Command routine() {
        return sequential(
                follow(follower, path1()),
                waitMs(5000),
                hold(follower, poseFactory.of(30, 12, 180)),
                waitMs(5000),
                follow(follower, path2()),
                waitMs(5000),
                follow(follower, path3()),
                waitMs(5000),
                follow(follower, path4())
        );
    }

    @Override
    public void init() {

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
        follower.update();
        Scheduler.execute();
    }
}

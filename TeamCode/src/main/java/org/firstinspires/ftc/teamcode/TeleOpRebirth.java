package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.meta.FlywheelClass;

@TeleOp (name = "TeleOp^3")
public class TeleOpRebirth extends LinearOpMode {
    // SEASON THREE WOOOOOOOOOOOOOO

    private DcMotorEx frontLeft;
    private DcMotorEx frontRight;
    private DcMotorEx backLeft;
    private DcMotorEx backRight;

    FlywheelClass shooter = new FlywheelClass();

//    public DcMotorEx shooterMotor;
//    // my god there's two of them
//    public DcMotorEx shooterMotor2;
    public Servo shooterServo;
    public Servo shooterLight;

    public CRServo turretServo;
    public DcMotor turretTransfer;

    public Servo flowerRamp1;
    public Servo flowerRamp2;

    public DcMotorEx intakeMotor;

    public boolean toggle = false;
    public boolean intakeToggle = false;
    public boolean reverseToggle = false;
    public boolean transferToggle = false;
    public boolean typeToggle = true;

    public double currentVel = 3250;
    public double velPresetOff = 0;

    // i guess we countin game pieces now
    public int ballCounter = 0;
    public DigitalChannel beamBreak;

    // LIMExLIGHT
    public Limelight3A limelight;
    public double lastRecordedArea;
    public LLResult result;
    public boolean limetoggle = false;


    public void whereAmI() {
        if (result != null && result.isValid()) {
            Pose3D botpose = result.getBotpose();
            if (botpose != null) {
                double x = botpose.getPosition().x;
                double y = botpose.getPosition().y;
                telemetry.addData("MT1 Location", "(" + x + ", " + y + ")");
            }
        }
    }

    public void locatify() {
        limelight.pipelineSwitch(1);
        result = limelight.getLatestResult();
        if (result != null && result.isValid()) {
            double tx = result.getTx(); // How far left or right the target is (degrees)
            double ty = result.getTy(); // How far up or down the target is (degrees)
            double ta = result.getTa(); // How big the target looks (0%-100% of the image)

            telemetry.addData("Target X", tx);
            telemetry.addData("Target Y", ty);
            telemetry.addData("Target Area", ta);
            lastRecordedArea = ta;
        } else {
            telemetry.addData("Limelight", "No Targets");
        }
        whereAmI();
    }

    @Override
    public void runOpMode() {
        shooter.init(hardwareMap);

        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");

        backLeft.setDirection(DcMotorEx.Direction.REVERSE);

//        shooterMotor = hardwareMap.get(DcMotorEx.class, "shootMotor");
//        shooterMotor2 = hardwareMap.get(DcMotorEx.class, "shootMotor2");
//        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        shooterMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
//        shooterMotor2.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterServo = hardwareMap.get(Servo.class, "shooterServo");
        shooterServo.setDirection(Servo.Direction.REVERSE);
        shooterLight = hardwareMap.get(Servo.class, "shooterLight");

        turretServo = hardwareMap.get(CRServo.class, "turretServo");
        turretTransfer = hardwareMap.get(DcMotor.class, "turretTransfer");
        turretTransfer.setDirection(DcMotorSimple.Direction.REVERSE);
//        magLimit = hardwareMap.get(DigitalChannel.class, "magLimit");

        flowerRamp1 = hardwareMap.get(Servo.class, "flowerRamp1");
        flowerRamp2 = hardwareMap.get(Servo.class, "flowerRamp2");
        flowerRamp2.setDirection(Servo.Direction.REVERSE);

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100); // This sets how often we ask Limelight for data (100 times per second)
        limelight.start();
        limelight.pipelineSwitch(0);

        waitForStart();
        while(opModeIsActive()) {
            telemetry.addData("Shooter RPM", shooter.getRPMMotor2());
            telemetry.update();

            double leftFrontPower;
            double rightFrontPower;
            double leftBackPower;
            double rightBackPower;

            // Gamepad movement code (obviously)
            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            leftFrontPower = Range.clip(drive + turn + strafe, -1, 1);
            rightFrontPower = Range.clip(drive - turn - strafe, -1, 1);
            leftBackPower = Range.clip(drive + turn - strafe, -1, 1);
            rightBackPower = Range.clip(drive - turn + strafe, -1, 1);

            // Speed control buttons
            if (gamepad1.left_bumper) {
                leftFrontPower /= 2;
                leftBackPower /= 2;
                rightFrontPower /= 2;
                rightBackPower /= 2;
            }

            /* if (gamepad1.right_bumper) {
                leftFrontPower *= 1.8;
                leftBackPower *= 1.8;
                rightFrontPower *= 1.8;
                rightBackPower *= 1.8;
            } */

            // Sets the power when gamepad
            frontLeft.setPower(leftFrontPower /* /= 1.8 */);
            frontRight.setPower(rightFrontPower /* /= 1.8 */);
            backLeft.setPower(leftBackPower /* /= 1.8 */);
            backRight.setPower(rightBackPower /* /= 1.8 */);

            if (toggle) {
                //    locatify();
                // shooterMotor.setVelocity(currentVel);
                // shooterMotor2.setVelocity(currentVel);

                shooter.setRPM(currentVel);
                shooterLight.setPosition(0.5);
            } else {
                //    limelight.pipelineSwitch(0);
                // shooterMotor.setVelocity(0);
                // shooterMotor2.setVelocity(0);

                shooter.stopMotor();
                shooterLight.setPosition(0.277);
            }

            if (transferToggle && !reverseToggle) {
                turretTransfer.setPower(1);
            } else if (transferToggle && reverseToggle) {
                turretTransfer.setPower(-1);
            } else {
                turretTransfer.setPower(0);
            }

            if (typeToggle) {
                shooterServo.setPosition(1);
                //shooterLight.setPosition(0.388);
            } else {
                shooterServo.setPosition(0.47);
                //shooterLight.setPosition(0.7);
            }

            if (gamepad1.bWasPressed()) {
                toggle = !toggle;
            }
            if (gamepad1.yWasPressed()) {
                transferToggle = !transferToggle;
            }
            if (gamepad2.xWasPressed()) {
                typeToggle = !typeToggle;
            }

            if (gamepad2.dpadLeftWasPressed()) {
                flowerRamp1.setPosition(0.1155);
                flowerRamp2.setPosition(0.1155);
            } else if (gamepad2.dpadUpWasPressed()) {
                flowerRamp1.setPosition(0.429);
                flowerRamp2.setPosition(0.429);
            } else if (gamepad2.dpadRightWasPressed()) {
                flowerRamp1.setPosition(0.5);
                flowerRamp2.setPosition(0.5);
            }

//            if (gamepad2.left_trigger_pressed) {
//                turretServo.setPower(1);
//            } else if (gamepad2.right_trigger_pressed) {
//                turretServo.setPower(-1);
//            } else {
//                turretServo.setPower(0);
//            }

//            if (gamepad1.dpadUpWasPressed() && currentVel < 2360) {
//                currentVel += 236;
//            } else if (gamepad1.dpadDownWasPressed() && currentVel > 0) {
//                currentVel -= 236;
            /*}*/  if (gamepad2.dpadUpWasPressed() && currentVel < 3250) {
                currentVel += 250;
            } else if (gamepad2.dpadDownWasPressed() && currentVel > 2500) {
                currentVel -= 250;
            }

            if (gamepad2.aWasPressed()) {
                intakeToggle = !intakeToggle;
            }
            if (gamepad2.bWasPressed()) {
                reverseToggle = !reverseToggle;
            }
            if (intakeToggle && !reverseToggle) {
                intakeMotor.setPower(1);
            } else if (intakeToggle && reverseToggle){
                intakeMotor.setPower(-1);
            } else {
                intakeMotor.setPower(0);
            }

            /* 以下のコードは、「コントローラ2」が動作する必要があります。
            translation: The following code requires "controller 2" for operation. */
//            if (gamepad2.aWasPressed()) {
//                limetoggle = !limetoggle;
//            }
//
//            if (limetoggle) {
//                locatify();
//            } else {
//                limelight.pipelineSwitch(0);
//            }

            // so what if i just stole the code from last season
//            if (lastRecordedArea <= 3) {
//                currentVel = 1416;
//            } else if (lastRecordedArea > 3 && lastRecordedArea < 10) {
//                currentVel = 944;
//            } else if (lastRecordedArea >= 10) {
//                currentVel = 472;
//            }
        }
    }
}

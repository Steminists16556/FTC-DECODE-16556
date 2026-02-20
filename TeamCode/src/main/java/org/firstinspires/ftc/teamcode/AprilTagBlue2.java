package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.mechanisms.aprilTagWebcam;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@Autonomous
public class AprilTagBlue2 extends LinearOpMode {

    DcMotor backLeft, frontLeft, backRight, frontRight;


    DcMotor intake, outtake1, outtake2;
    Servo leftServo;

    aprilTagWebcam aprilTagCam = new aprilTagWebcam();


    double targetX = 26.1929;
    double targetZ = 9.5648;
    int TARGET_TAG_ID = 20;

    @Override
    public void runOpMode() {


        backLeft  = hardwareMap.dcMotor.get("backLeft");
        frontLeft = hardwareMap.dcMotor.get("frontLeft");
        backRight = hardwareMap.dcMotor.get("backRight");
        frontRight= hardwareMap.dcMotor.get("frontRight");

        intake   = hardwareMap.dcMotor.get("intake");
        outtake1 = hardwareMap.dcMotor.get("outtake1");
        outtake2 = hardwareMap.dcMotor.get("outtake2");
        leftServo= hardwareMap.servo.get("leftServo");

        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        resetEncoders();


        aprilTagCam.init(hardwareMap, telemetry);

        telemetry.addLine("READY");
        telemetry.update();
        waitForStart();


        drive(0.7, -1900, 0, 0);
        drive(0.6, 0, 150, 0);
        drive(0.5, 0, 0, 50);

        telemetry.addLine("STARTING APRILTAG SEARCH");
        telemetry.update();

        boolean scored = false;


        while (opModeIsActive() && !scored) {

            aprilTagCam.update();
            AprilTagDetection tag = aprilTagCam.getTagBySpecificId(TARGET_TAG_ID);


            if (tag == null) {
                telemetry.addLine("Searching for AprilTag...");
                telemetry.update();


                driveRobot(0, 0.15, 0.20);
                sleep(20);
                continue;
            }

            // 🎯 TAG SEEN → GET POSE
            double x = tag.ftcPose.x;
            double z = tag.ftcPose.z;
            double yaw = tag.ftcPose.yaw;

            double errorX = targetX - x;
            double errorZ = targetZ - z;
            double errorYaw = -yaw;

            // Convert error → motor power
            double strafePower = clamp(errorX * 0.04, -0.4, 0.4);
            double drivePower  = clamp(errorZ * 0.04, -0.4, 0.4);
            double turnPower   = clamp(errorYaw * 0.01, -0.3, 0.3);

            driveRobot(drivePower, strafePower, turnPower);

            // Check if we reached exact scoring pose
            boolean xGood = Math.abs(errorX) < 1.0;
            boolean zGood = Math.abs(errorZ) < 1.5;
            boolean yawGood = Math.abs(errorYaw) < 3;

            telemetry.addData("Tag X", x);
            telemetry.addData("Tag Z", z);
            telemetry.addData("Yaw", yaw);
            telemetry.update();

            // 🟢 SHOOT ONLY WHEN TARGET X & Z ARE MET
            if (xGood && zGood && yawGood) {

                telemetry.addLine("TARGET POSE REACHED → SHOOTING");
                telemetry.update();

                driveRobot(0,0,0);
                sleep(300);

                intake.setPower(-1);
                leftServo.setPosition(0.4);
                outtake1.setPower(-0.8);
                outtake2.setPower(0.8);

                sleep(1200);

                intake.setPower(0);
                outtake1.setPower(0);
                outtake2.setPower(0);

                scored = true;   // exit loop
            }

            sleep(20);
        }

        // PARK AFTER SCORING
        drive(0.7, 0, 900, 0);
    }

    // ENCODER DRIVE FUNCTION
    public void drive(double power, int forward, int strafe, int turn) {

        resetEncoders();

        int bl = forward + strafe + turn;
        int fl = forward - strafe + turn;
        int br = forward - strafe - turn;
        int fr = forward + strafe - turn;

        backLeft.setTargetPosition(bl);
        frontLeft.setTargetPosition(fl);
        backRight.setTargetPosition(br);
        frontRight.setTargetPosition(fr);

        backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        backLeft.setPower(power);
        frontLeft.setPower(power);
        backRight.setPower(power);
        frontRight.setPower(power);

        while (opModeIsActive() &&
                (backLeft.isBusy() || frontLeft.isBusy() ||
                        backRight.isBusy() || frontRight.isBusy())) {
            idle();
        }

        driveRobot(0,0,0);
        sleep(150);
    }

    void resetEncoders() {
        DcMotor[] motors = {frontLeft, frontRight, backLeft, backRight};
        for (DcMotor m : motors) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
    }

    void driveRobot(double drive, double strafe, double turn) {
        frontLeft.setPower(drive + strafe + turn);
        frontRight.setPower(drive - strafe - turn);
        backLeft.setPower(drive - strafe + turn);
        backRight.setPower(drive + strafe - turn);
    }

    double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }
}

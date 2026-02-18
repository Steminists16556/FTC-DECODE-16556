package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;

import java.util.List;

@Autonomous
public class AprilTagBlue extends LinearOpMode {

    DcMotor backLeft, frontLeft, backRight, frontRight;
    DcMotor intake, outtake1, outtake2;
    Servo leftServo;

    VisionPortal visionPortal;
    AprilTagProcessor aprilTag;

    double targetX = 2.9;
    double targetZ = -8.6;
    int TARGET_TAG_ID = 24;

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


        aprilTag = new AprilTagProcessor.Builder().build();
        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .addProcessor(aprilTag)
                .build();

        telemetry.addLine("Ready to start");
        telemetry.update();

        waitForStart();


        drive(0.7, -1900, 0, 0);  // forward
        drive(0.6, 0, 150, 0);    // strafe
        drive(0.5, 0, 0, 50);     // small turn

        telemetry.addLine("Starting AprilTag alignment...");
        telemetry.update();


        while (opModeIsActive()) {

            List<AprilTagDetection> detections = aprilTag.getDetections();
            AprilTagDetection tag = null;

            for (AprilTagDetection detection : detections) {
                if (detection.id == TARGET_TAG_ID) {
                    tag = detection;
                    break;
                }
            }

            if (tag == null) {
                telemetry.addLine("Target tag not visible...");
                telemetry.update();
                driveRobot(0,0,0);
                continue;
            }

            double x = tag.ftcPose.x;
            double z = tag.ftcPose.z;
            double yaw = tag.ftcPose.yaw;

            double errorX = targetX - x;
            double errorZ = targetZ - z;
            double errorYaw = -yaw;

            double strafePower = clamp(errorX * 0.04, -0.4, 0.4);
            double drivePower  = clamp(errorZ * 0.04, -0.4, 0.4);
            double turnPower   = clamp(errorYaw * 0.01, -0.3, 0.3);

            driveRobot(drivePower, strafePower, turnPower);

            boolean aligned =
                    Math.abs(errorX) < 1.0 &&
                            Math.abs(errorZ) < 1.5 &&
                            Math.abs(errorYaw) < 3;

            telemetry.addData("X", x);
            telemetry.addData("Z", z);
            telemetry.addData("Yaw", yaw);
            telemetry.addData("Aligned", aligned);
            telemetry.update();

            if (aligned) break;
        }

        driveRobot(0,0,0);

        // ---------------- SHOOT ----------------
        sleep(300);
        intake.setPower(-1);
        leftServo.setPosition(0.4);
        outtake1.setPower(-0.8);
        outtake2.setPower(0.8);

        sleep(1200);

        intake.setPower(0);
        outtake1.setPower(0);
        outtake2.setPower(0);

        // Park
        drive(0.7, 0, 900, 0);

        visionPortal.close();
    }

    // =========================================================
    // ENCODER DRIVE (FIXED)
    // =========================================================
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
            idle(); // VERY IMPORTANT for vision thread
        }

        driveRobot(0,0,0);
        sleep(150);
    }

    // Reset encoders helper
    void resetEncoders() {
        DcMotor[] motors = {frontLeft, frontRight, backLeft, backRight};
        for (DcMotor m : motors) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
    }

    // Mecanum power drive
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
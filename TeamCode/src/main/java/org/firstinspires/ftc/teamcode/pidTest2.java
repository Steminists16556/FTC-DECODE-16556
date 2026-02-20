package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class pidTest2 extends OpMode {

    DcMotorEx backLeft;
    DcMotorEx frontLeft;
    DcMotorEx backRight;
    DcMotorEx frontRight;
    DcMotorEx intake;
    DcMotorEx outtake1;
    DcMotorEx outtake2;
    Servo leftServo;

    // Desired shooter RPM
    double RPM = 6000;

    // Motor encoder ticks per revolution (GoBilda 5202 example)
    double ticksPerRev = 537.6;

    @Override
    public void init() {

        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        outtake1 = hardwareMap.get(DcMotorEx.class, "outtake1");
        outtake2 = hardwareMap.get(DcMotorEx.class, "outtake2");
        leftServo = hardwareMap.servo.get("leftServo");

        // Use built-in velocity PIDF
        outtake1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // OPTIONAL: Set custom PIDF coefficients (tune these if needed)
        // outtake1.setVelocityPIDFCoefficients(10, 3, 0, 0);
        // outtake2.setVelocityPIDFCoefficients(10, 3, 0, 0);
    }

    @Override
    public void loop() {

        double forward = gamepad1.left_stick_y;
        double strafe = gamepad1.right_stick_x;
        double turn = 0.7 * gamepad1.left_stick_x;
        double in = gamepad2.left_stick_y;

        // Drive
        backLeft.setPower(forward + strafe - turn);
        frontLeft.setPower(forward - strafe - turn);
        backRight.setPower(-forward + strafe - turn);
        frontRight.setPower(-forward - strafe - turn);

        intake.setPower(in);

        // Servo controls
        if (gamepad2.x) {
            leftServo.setPosition(0.4);
        }

        if (gamepad2.b) {
            leftServo.setPosition(0.8);
        }

        // Convert RPM to ticks per second
        double targetVelocity = (RPM / 60.0) * ticksPerRev;

        if (gamepad2.dpad_up) {
            outtake1.setVelocity(-targetVelocity);
            outtake2.setVelocity(targetVelocity);
        }

        if (gamepad2.dpad_down) {
            outtake1.setVelocity(targetVelocity);
            outtake2.setVelocity(-targetVelocity);
        }

        if (!gamepad2.dpad_up && !gamepad2.dpad_down) {
            outtake1.setVelocity(0);
            outtake2.setVelocity(0);
        }
    }
}

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

@TeleOp
public class pidTest3 extends OpMode {

    DcMotorEx backLeft;
    DcMotorEx frontLeft;
    DcMotorEx backRight;
    DcMotorEx frontRight;
    DcMotorEx intake;
    DcMotorEx outtake1;
    DcMotorEx outtake2;
    Servo leftServo;

    double Kp = 0.0005;
    double Ki = 0.0000003;
    double Kd = 0.0001;

    double targetRPM = 6000;
    double ticksPerRev = 537.6;

    double integral = 0;
    double lastError = 0;
    double lastTime;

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

        outtake1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        lastTime = System.nanoTime();
    }

    @Override
    public void loop() {

        // ---------------- DRIVE ----------------
        double forward = gamepad1.left_stick_y;
        double strafe = gamepad1.right_stick_x;
        double turn = 0.7 * gamepad1.left_stick_x;
        double in = gamepad2.left_stick_y;

        backLeft.setPower(forward + strafe - turn);
        frontLeft.setPower(forward - strafe - turn);
        backRight.setPower(-forward + strafe - turn);
        frontRight.setPower(-forward - strafe - turn);

        intake.setPower(in);

        // ---------------- SERVO ----------------
        if (gamepad2.x) leftServo.setPosition(0.4);
        if (gamepad2.b) leftServo.setPosition(0.8);

        // ---------------- SHOOTER PID ----------------
        if (gamepad2.dpad_up || gamepad2.dpad_down) {

            // Convert RPM to ticks/sec
            double targetVelocity = (targetRPM / 60.0) * ticksPerRev;

            // If shooting reverse
            if (gamepad2.dpad_down) {
                targetVelocity *= -1;
            }

            // Get current velocity (ticks/sec)
            double currentVelocity = outtake1.getVelocity();

            // Time delta
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1e9;
            lastTime = now;

            if (dt <= 0) return; // safety

            // PID math
            double error = targetVelocity - currentVelocity;
            integral += error * dt;

            // Prevent integral windup
            integral = Range.clip(integral, -10000, 10000);

            double derivative = (error - lastError) / dt;

            double output =
                    (Kp * error) +
                            (Ki * integral) +
                            (Kd * derivative);

            // Clip motor power
            output = Range.clip(output, -1, 1);

            outtake1.setPower(output);
            outtake2.setPower(output);

            lastError = error;

        } else {

            // Stop shooter and reset PID
            outtake1.setPower(0);
            outtake2.setPower(0);

            integral = 0;
            lastError = 0;
        }
    }
}

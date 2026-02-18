package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

@TeleOp
public class pidTest extends OpMode {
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

    double RPM = 6000;

    double integral = 0;
    double lastError = 0;
    double last;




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
        last = System.nanoTime();


    }
    public void loop (){



        double forward = gamepad1.left_stick_y;
        double strafe = gamepad1.right_stick_x;
        double turn = 0.7 * gamepad1.left_stick_x;
        double in = gamepad2.left_stick_y;
        boolean shoot = gamepad2.dpad_up;


        backLeft.setPower(forward + strafe + turn);
        frontLeft.setPower(forward - strafe + turn);
        backRight.setPower(-forward + strafe + turn);
        frontRight.setPower(-forward - strafe + turn);
        intake.setPower(in);

        if (gamepad2.x) {
            leftServo.setPosition(0.4);
        }

        if (gamepad2.b) {
            leftServo.setPosition(0.8);
        }

        if (gamepad2.dpad_up) {
            outtake1.setVelocity(-2800);
            outtake2.setVelocity(2800);
        }

        if (gamepad2.dpad_down) {
            outtake1.setVelocity(2800);
            outtake2.setVelocity(-2800);
        }

        double ticksRev = 537.6;
        double targetRPM = (RPM / 60.0) * ticksRev;

        double currentRPM = outtake1.getVelocity();outtake2.getVelocity();
        long now = System.nanoTime();
        double dt = (now - last) / 1e9;
        last = now;

        double error = targetRPM - currentRPM;
        integral += error * dt;
        double derivative = (error - lastError)/dt;
        double output = (Kp * error)
                +(Ki * integral)
                +(Kd * derivative);
        output = Range.clip(output, 0, 1);
        outtake1.setPower(output);
        outtake2.setPower(output);
        lastError = error;




    }


}

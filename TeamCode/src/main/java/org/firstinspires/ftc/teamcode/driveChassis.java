package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
public class driveChassis extends OpMode {
    DcMotor backLeft;
    DcMotor frontLeft;
    DcMotor backRight;
    DcMotor frontRight;
    DcMotor intake;
    DcMotor outtake1;
    DcMotor outtake2;
    Servo leftServo;

    public void init (){


        backLeft = hardwareMap.dcMotor.get("backLeft");
        frontLeft = hardwareMap.dcMotor.get("frontLeft");
        backRight = hardwareMap.dcMotor.get("backRight");
        frontRight = hardwareMap.dcMotor.get("frontRight");
        intake = hardwareMap.dcMotor.get("intake");
        outtake1 = hardwareMap.dcMotor.get("outtake1");
        outtake2 = hardwareMap.dcMotor.get("outtake2");
        leftServo = hardwareMap.servo.get("leftServo");


    }


    public void loop (){



        double forward = gamepad1.left_stick_y;
        double strafe = gamepad1.right_stick_x;
        double turn = 0.7 * gamepad1.left_stick_x;
        double in = gamepad2.left_stick_y;


        backLeft.setPower(-forward + strafe - turn);
        frontLeft.setPower(-forward - strafe - turn);
        backRight.setPower(forward + strafe - turn);
        frontRight.setPower(forward - strafe - turn);
        intake.setPower(in);

        if (gamepad2.x) {
            leftServo.setPosition(0.4);
            }

        if (gamepad2.b) {
            leftServo.setPosition(0.8);
        }

        if (gamepad2.dpad_up) {
            outtake1.setPower(-1 * 0.9);
            outtake2.setPower(1 * 0.9);
        } else {
            outtake1.setPower(0);
            outtake2.setPower(0);
        }

        if (gamepad2.dpad_down) {
            outtake1.setPower(1 * 0.9);
            outtake2.setPower(-1 * 0.9);
        } else {
            outtake1.setPower(0);
            outtake2.setPower(0);
        }


    }


}

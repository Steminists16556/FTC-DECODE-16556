package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.sun.tools.javac.tree.DCTree;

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

    public void init() {


        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        outtake1 = hardwareMap.get(DcMotorEx.class, "outtake1");
        outtake2 = hardwareMap.get(DcMotorEx.class, "outtake2");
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

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@Autonomous
public class newAutoB extends LinearOpMode {
    DcMotor backLeft;
    DcMotor frontLeft;
    DcMotor backRight;
    DcMotor frontRight;
    DcMotor intake;
    DcMotor outtake1;
    DcMotor outtake2;
    Servo leftServo;

    @Override

    public void runOpMode() {


        backLeft = hardwareMap.dcMotor.get("backLeft");
        frontLeft = hardwareMap.dcMotor.get("frontLeft");
        backRight = hardwareMap.dcMotor.get("backRight");
        frontRight = hardwareMap.dcMotor.get("frontRight");
        intake = hardwareMap.dcMotor.get("intake");
        outtake1 = hardwareMap.dcMotor.get("outtake1");
        outtake2 = hardwareMap.dcMotor.get("outtake2");
        leftServo = hardwareMap.servo.get("leftServo");


        waitForStart();
        



        drive(1, -1900, 0, 0);
        drive(1, 0, 150, 0);
        drive(1, 0, 0, 50);


        sleep(30);
        intake.setPower(-1);
        leftServo.setPosition(0.4);
        outtake1.setPower(-1 * 0.8);
        outtake2.setPower(1 * 0.8);

        sleep(1200);

        intake.setPower(0);
        outtake1.setPower(0);
        outtake2.setPower(0);


        drive(1, 0, 900, 0);

    }

    public void drive(double power, int forward, int strafe, int turn) {


        backLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);


        backLeft.setPower(power * .5);
        frontLeft.setPower(power * .5);
        backRight.setPower(power * .5);
        frontRight.setPower(power * .5);


        backLeft.setTargetPosition(-forward + strafe - turn);
        frontLeft.setTargetPosition(-forward - strafe - turn);
        backRight.setTargetPosition(forward + strafe - turn);
        frontRight.setTargetPosition(forward - strafe - turn);


        backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);


        while (backLeft.isBusy() && frontLeft.isBusy() && frontRight.isBusy() && backRight.isBusy()) {


        }


        sleep(200);
    }


}



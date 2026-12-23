package org.firstinspires.ftc.teamcode.main;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Vector;
import com.pedropathing.math.Vector2D;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorController;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name="TeleOP", group="Iterative OpMode")
public class TeleOP extends OpMode {

    private static final Vector2D target_pos = Vector2D.cartesian(10, 10);
    //target pos in inches relative to robot start pos
    private static final double min_dist = 60;
    private static final double max_dist = 100;
    // min / max distances for shooting
    private static final double shooter_rpm = 5000;

    private Follower follower;
    private DcMotorEx shooter;
    private DcMotor intake;
    private Servo hood;
    private Servo turret;
    private DcMotor transfer;

    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter.setVelocityPIDFCoefficients(100, 1, 1, 1);

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        transfer = hardwareMap.get(DcMotor.class, "transfer");
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        hood = hardwareMap.get(Servo.class, "hood");
        turret = hardwareMap.get(Servo.class, "turret");

        follower = Constants.create(hardwareMap);
    }

    @Override
    public void loop() {
        shooter.setVelocity(shooter_rpm * 4 / 5);

        Vector2D target_vector = target_pos.minus(follower.pose().toVector2D()).normalized();
        double target_angle = Math.atan2(
                target_vector.det(Vector2D.polar(1, follower.pose().heading())),
                target_vector.dot(Vector2D.polar(1, follower.pose().heading()))
        );

        turret.setPosition(target_angle / Math.PI / 2 + 0.5);

        double target_dist = follower.pose().toVector2D().distance(target_pos);
        hood.setPosition(Math.pow((target_dist - min_dist) / (max_dist - min_dist), 1.5));

        if(gamepad1.left_bumper) intake.setPower(1);
        else intake.setPower(0);
        if( gamepad1.right_bumper &&
            min_dist <= target_dist &&
            target_dist <= max_dist) transfer.setPower(1);
        else transfer.setPower(0);

        ManualDrive.driveOrHold(
                follower,
                -gamepad1.left_stick_y * 0.5,
                gamepad1.left_stick_x * 0.5,
                gamepad1.right_stick_x * 0.5
        );
        follower.update();
    }
}
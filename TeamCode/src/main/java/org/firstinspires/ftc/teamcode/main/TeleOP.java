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
    private static final Vector2D target_pos = Vector2D.cartesian(0, 70.75);
    //target pos in inches relative to robot start pos
    private static final double min_dist = 24;
    private static final double max_dist = 50;
    // min / max distances for shooting
    private static final double shooter_rpm = 5000;
    // goBILDA 6000 RPM Yellow Jacket (1:1), encoder ticks per motor revolution
    private static final double shooter_ticks_per_rev = 28;

    private Follower follower;
    private DcMotorEx shooter;
    private DcMotor intake;
    private Servo hood;
    private Servo turret;
    private DcMotor transfer;
    private DcMotorEx iris;

    @Override
    public void init() {
//        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
//        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//        shooter.setVelocityPIDFCoefficients(10, 0, 0, 11.7); // starting point, needs tuning
//
//        intake = hardwareMap.get(DcMotor.class, "intake");
//        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//
//        transfer = hardwareMap.get(DcMotor.class, "transfer");
//        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//
//        iris = hardwareMap.get(DcMotorEx.class, "iris");
//        iris.setMode(DcMotor.RunMode.RUN_TO_POSITION);
//        iris.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        iris.setPositionPIDFCoefficients(100);
//        iris.setTargetPositionTolerance(2);
//
//        hood = hardwareMap.get(Servo.class, "hood");
//        turret = hardwareMap.get(Servo.class, "turret");

        follower = Constants.create(hardwareMap);
    }

    @Override
    public void loop() {
//        shooter.setVelocity(shooter_rpm * shooter_ticks_per_rev / 60);
//
//        Vector2D target_vector = target_pos.minus(follower.pose().toVector2D()).normalized();
//        double target_angle = Math.atan2(
//                target_vector.det(Vector2D.polar(1, follower.pose().heading())),
//                target_vector.dot(Vector2D.polar(1, follower.pose().heading()))
//        );
//
//        turret.setPosition(target_angle / Math.PI / 2 + 0.5);
//
//        double target_dist = follower.pose().toVector2D().distance(target_pos);
//        hood.setPosition(Math.pow((target_dist - min_dist) / (max_dist - min_dist), 1.5));
//
//        if(gamepad1.left_bumper) intake.setPower(1);
//        else intake.setPower(0);
//        if( gamepad1.right_bumper &&
//            min_dist <= target_dist &&
//            target_dist <= max_dist) transfer.setPower(1);
//        else transfer.setPower(0);
//
//        if(gamepad1.right_trigger_pressed  &&
//                min_dist <= target_dist &&
//                target_dist <= max_dist) iris.setTargetPosition(10);
//        else iris.setTargetPosition(0);

        Vector2D drive = Vector2D.cartesian(-gamepad1.left_stick_x, -gamepad1.left_stick_y);
        if(drive.distance(Vector2D.zero()) < 0.6) drive = Vector2D.zero();
        follower.manual(
                drive.y() * 0.3,
                drive.x() * 0.3,
                -gamepad1.right_stick_x * 0.3
        );
        follower.update();

        telemetry.addData("xpos", follower.pose().x());
        telemetry.addData("ypos", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());
    }
}
package org.firstinspires.ftc.teamcode.main;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class Auto extends OpMode {
    private static final Vector2D target_pos = Vector2D.cartesian(0, 70.75);
    //target pos in inches relative to robot start pos
    private static final double min_dist = 24;
    private static final double max_dist = 50;
    // min / max distances for shooting
    private static final double shooter_rpm = 5000;

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private DcMotorEx shooter;
    private DcMotor intake;
    private Servo hood;
    private Servo turret;
    private DcMotor transfer;
    private DcMotorEx iris;
    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter.setVelocityPIDFCoefficients(10, 0, 0, 11.7); // starting point, needs tuning

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        transfer = hardwareMap.get(DcMotor.class, "transfer");
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        iris = hardwareMap.get(DcMotorEx.class, "iris");
        iris.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        iris.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        iris.setPositionPIDFCoefficients(100);
        iris.setTargetPositionTolerance(2);

        hood = hardwareMap.get(Servo.class, "hood");
        turret = hardwareMap.get(Servo.class, "turret");

        follower = Constants.create(hardwareMap);

        Scheduler.reset();
    }

    @Override
    public void start() {

    }

    @Override
    public void loop() {
        follower.update();
    }
}
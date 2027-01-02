package org.firstinspires.ftc.teamcode.main;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "TeleOP", group = "Drive")
public class TeleOP extends OpMode {
    private static final double DEADZONE = 0.10;

    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private boolean enabled;

    @Override
    public void init() {
        frontLeft = driveMotor("lf", DcMotor.Direction.REVERSE);
        frontRight = driveMotor("rf", DcMotor.Direction.FORWARD);
        backLeft = driveMotor("lb", DcMotor.Direction.REVERSE);
        backRight = driveMotor("rb", DcMotor.Direction.FORWARD);
        telemetry.addLine(instructions());
    }

    private DcMotor driveMotor(String name, DcMotor.Direction direction) {
        DcMotor motor = hardwareMap.get(DcMotor.class, name);
        motor.setPower(0);
        motor.setDirection(direction);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        return motor;
    }

    private static double axis(double value) {
        if (Math.abs(value) <= DEADZONE) return 0;
        return Math.copySign((Math.abs(value) - DEADZONE) / (1 - DEADZONE), value);
    }

    @Override
    public void loop() {
        double forward = axis(-gamepad1.left_stick_y);
        double right = axis(gamepad1.left_stick_x);
        double turn = axis(gamepad1.right_stick_x);

        drive(forward, right, turn);

        telemetry.addData("Raw forward / right / turn", "%.3f / %.3f / %.3f",
                -gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        telemetry.addData("Front L / R", "%.2f / %.2f", frontLeft.getPower(), frontRight.getPower());
        telemetry.addData("Back L / R", "%.2f / %.2f", backLeft.getPower(), backRight.getPower());
    }

    protected String instructions() {
        return "Center sticks, then hold left bumper to drive. Release to stop.";
    }

    protected void drive(double forward, double right, double turn) {
        if (!gamepad1.left_bumper) {
            enabled = false;
        } else if (forward == 0 && right == 0 && turn == 0) {
            enabled = true;
        }

        mix(forward, right, turn, enabled ? 1 : 0);
        telemetry.addData("Drive", enabled ? "Enabled" : "Center sticks and hold left bumper");
    }

    protected void mix(double forward, double right, double turn, double power) {
        double scale = power / Math.max(1, Math.abs(forward) + Math.abs(right) + Math.abs(turn));
        setDrive((forward + right + turn) * scale, (forward - right - turn) * scale,
                 (forward - right + turn) * scale, (forward + right - turn) * scale);
    }

    private void setDrive(double fl, double fr, double bl, double br) {
        frontLeft.setPower(fl);
        frontRight.setPower(fr);
        backLeft.setPower(bl);
        backRight.setPower(br);
    }

    @Override
    public void stop() {
        enabled = false;
        setDrive(0, 0, 0, 0);
    }
}

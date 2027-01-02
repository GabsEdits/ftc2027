package org.firstinspires.ftc.teamcode.main;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Smooth Drive", group = "Drive")
public class SmoothDrive extends TeleOP {
    private static final double SLOW_POWER = 0.30;
    private static final double RAMP_PER_SECOND = 10.0;

    private boolean armed, previousA, previousUp, previousDown, previousX;
    private boolean smoothing;
    private int turnPercent;
    private double lastTime, forward, right, turn;

    @Override
    protected String instructions() {
        return "Center sticks and tap A to arm. B disables drive. Hold LB for slow mode.";
    }

    @Override
    public void start() {
        armed = false;
        previousA = gamepad1.a;
        previousUp = gamepad1.dpad_up;
        previousDown = gamepad1.dpad_down;
        previousX = gamepad1.x;
        smoothing = false;
        turnPercent = 70;
        forward = right = turn = 0;
        lastTime = getRuntime();
    }

    @Override
    protected void drive(double targetForward, double targetRight, double targetTurn) {
        double now = getRuntime();
        double step = RAMP_PER_SECOND * Math.max(0, Math.min(now - lastTime, 0.05));
        lastTime = now;

        if (gamepad1.b) {
            armed = false;
        } else if (gamepad1.a && !previousA && targetForward == 0 && targetRight == 0 && targetTurn == 0) {
            armed = true;
        }
        previousA = gamepad1.a;

        if (gamepad1.dpad_up && !previousUp) turnPercent = Math.min(100, turnPercent + 10);
        if (gamepad1.dpad_down && !previousDown) turnPercent = Math.max(30, turnPercent - 10);
        previousUp = gamepad1.dpad_up;
        previousDown = gamepad1.dpad_down;

        if (gamepad1.x && !previousX) smoothing = !smoothing;
        previousX = gamepad1.x;
        if (!smoothing) step = 1;

        if (armed) {
            forward = ramp(forward, curve(targetForward), step);
            right = ramp(right, curve(targetRight), step);
            turn = ramp(turn, curve(targetTurn) * turnPercent / 100.0, step);
        } else {
            forward = right = turn = 0;
        }
        mix(forward, right, turn, gamepad1.left_bumper ? SLOW_POWER : 1);
        telemetry.addData("Drive", !armed ? instructions() : gamepad1.left_bumper ? "Slow" : "Normal");
        telemetry.addData("Acceleration (X)", smoothing ? "Smooth" : "Instant");
        telemetry.addData("Turn (D-pad up/down)", "%d%%", turnPercent);
    }

    private static double curve(double value) {
        return 0.75 * value + 0.25 * value * value * value;
    }

    private static double ramp(double current, double target, double step) {
        // Never keep driving in the old direction after release or reversal.
        double limit = target * current <= 0 ? 0.25 : Math.abs(current) + step;
        if (step >= 1) return target;
        return Math.copySign(Math.min(Math.abs(target), limit), target);
    }
}

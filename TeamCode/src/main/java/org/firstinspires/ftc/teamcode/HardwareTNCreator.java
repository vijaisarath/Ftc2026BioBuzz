/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * This is NOT an opmode.
 * <p>
 * This class can be used to define all the specific hardware for a single robot.
 * In this case that robot is a Pushbot.
 * See PushbotTeleopTank_Iterative and others classes starting with "Pushbot" for usage examples.
 * <p>
 * This hardware class assumes the following device names have been configured on the robot:
 * Note:  All names are lower case and some have single spaces between words.
 * <p>
 * Motor channel:  Left  drive motor:        "left_drive"
 * Motor channel:  Right drive motor:        "right_drive"
 * Motor channel:  Manipulator drive motor:  "left_arm"
 * Servo channel:  Servo to open left claw:  "left_hand"
 * Servo channel:  Servo to open right claw: "right_hand"
 */
public class HardwareTNCreator {
    /* Public OpMode members. */
    public DcMotor frontLeftMotor = null;
    public DcMotor frontRightMotor = null;
    public DcMotor backLeftMotor = null;
    public DcMotor backRightMotor = null;

    public DcMotorEx shooterMotor;
    public DcMotor intakeMotor = null;

    public IMU imu;
    GoBildaPinpointDriver odo;

    public DcMotor flyWheelmotor = null;
    public DcMotor motor = null;

    public Servo armServo = null;
    public Servo clawServo = null;

    public Servo rgbLight = null;

    public CRServo leftIntake_srv = null;
    public CRServo rightIntake_srv = null;
    public CRServo pusher_srv = null;

    // Yellow Jacket 19.2:1
    private static final double TICKS_PER_REV = 537.7;

    // 30 degree movement
    public static final int LIMIT_TICKS = (int) Math.round(TICKS_PER_REV * 30.0 / 360.0);
    public static final double MOTOR_POWER = 0.1;

    public static final double SHOOTER_SPEED = 0.35;
    public final double INTAKE_SPEED = 1.00;

    public final double MOTOR_MAX_AUTO = 0.75;
    public final double MOTOR_MAX_MANUAL = 0.88;

    public final double SHOOTER_MAX_MANUAL = 0.8;
    public final double SHOOTER_MAX_AUTO = 0.6;
    public final double PUSHERSRV_MAX_AUTO = 0.20;
    public final double SHOOTER_TICKS_PER_REV = 28.0;
    public double SHOOTER_TARGET_RPM = 2780;//2570; //2610

    public final double SHOOTER_targetVelocity =  SHOOTER_TARGET_RPM * SHOOTER_TICKS_PER_REV / 60.0;
    public final double SHOOTER_TARGET_RPM_AUTO = 2720;

    public final double SHOOTER_targetVelocity_AUTO =  SHOOTER_TARGET_RPM_AUTO * SHOOTER_TICKS_PER_REV / 60.0;

    /*
    Shoot:
    Slow recovery after each ball: increase P by 10%.
    Oscillating or overshooting RPM: reduce P by 10%.
     */
    static final double P = 0.34;//21.50;
    static final double I = 0.015;//0.21;
    static final double D = 0.001;
    static final double F = 11.950;
    /*
    Empty rotate:
    Actual RPM consistently below target: increase F slightly.
    Actual RPM consistently above target: decrease F slightly.
    If you still have persistent speed error after tuning F and P, experiment with a small I value.

     */

    public  final double OFF    = 0.000;
    public final double RED    = 0.280;
    public  final double ORANGE = 0.333;
    public  final double YELLOW = 0.388;
    public  final double GREEN  = 0.500;
    public  final double BLUE   = 0.611;
    public  final double PURPLE = 0.700;
    public  final double WHITE  = 1.000;

    HardwareMap hardwareMap = null;
    private ElapsedTime period = new ElapsedTime();

    /* Constructor */
    public HardwareTNCreator() {
    }

    /* Initialize standard Hardware interfaces */
    public void init(HardwareMap hwMap) {
        // Save reference to Hardware map
        hardwareMap = hwMap;

        imu = hardwareMap.get(IMU.class, "imu");
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
                   /*
        Set the odometry pod positions relative to the point that the odometry computer tracks around.
        The X pod offset refers to how far sideways from the tracking point the
        X (forward) odometry pod is. Left of the center is a positive number,
        right of center is a negative number. the Y pod offset refers to how far forwards from
        the tracking point the Y (strafe) odometry pod is. forward of center is a positive number,
        backwards is a negative number.
         */
        odo.setOffsets(110.0, -68.0, DistanceUnit.MM); //these are tuned for 3110-0002-0001 Product Insight #1

        /*
        Set the kind of pods used by your robot. If you're using goBILDA odometry pods, select either
        the goBILDA_SWINGARM_POD, or the goBILDA_4_BAR_POD.
        If you're using another kind of odometry pod, uncomment setEncoderResolution and input the
        number of ticks per unit of your odometry pod.
         */
        odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        //odo.setEncoderResolution(13.26291192, DistanceUnit.MM);

        /*
        Set the direction that each of the two odometry pods count. The X (forward) pod should
        increase when you move the robot forward. And the Y (strafe) pod should increase when
        you move the robot to the left.
         */
        odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);

        frontLeftMotor = hardwareMap.dcMotor.get("fl");
        frontRightMotor = hardwareMap.dcMotor.get("fr");
        backLeftMotor = hardwareMap.dcMotor.get("bl");
        backRightMotor = hardwareMap.dcMotor.get("br");

        shooterMotor = hardwareMap.get(DcMotorEx.class, "shooter_motor" );
        intakeMotor = hardwareMap.dcMotor.get("intake_motor");

        leftIntake_srv = hardwareMap.crservo.get("lintake_srv");
        rightIntake_srv = hardwareMap.crservo.get("rintake_srv");
        pusher_srv = hardwareMap.crservo.get("push_srv");

        flyWheelmotor = hardwareMap.dcMotor.get("arm_motor");
        motor = hardwareMap.dcMotor.get("arm_ang_motor");

        armServo = hardwareMap.servo.get("arm_srv");
        clawServo = hardwareMap.servo.get("claw_srv");
        rgbLight = hardwareMap.servo.get("rgb_srv");

        frontLeftMotor.setDirection(DcMotor.Direction.REVERSE);// Changed
        frontRightMotor.setDirection(DcMotor.Direction.FORWARD);

        backLeftMotor.setDirection(DcMotor.Direction.REVERSE);
        backRightMotor.setDirection(DcMotor.Direction.FORWARD);//Changed

        // Set the drive motor run modes:
        // "RUN_USING_ENCODER" causes the motor to try to run at the specified fraction of full velocity
        // Note: We were not able to make this run mode work until we switched Channel A and B encoder wiring into
        // the motor controllers. (Neverest Channel A connects to MR Channel B input, and vice versa.)
        frontLeftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);



        shooterMotor.setDirection(DcMotor.Direction.FORWARD);
        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setVelocityPIDFCoefficients(
                P,I,D,F
        );


        intakeMotor.setDirection(DcMotor.Direction.FORWARD);

        leftIntake_srv.setDirection(DcMotorSimple.Direction.FORWARD);
        rightIntake_srv.setDirection(DcMotorSimple.Direction.REVERSE);
        pusher_srv.setDirection(DcMotorSimple.Direction.FORWARD);

        motor.setDirection(DcMotor.Direction.FORWARD);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

    }
}
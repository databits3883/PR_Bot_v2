package frc.robot.opmodes.teleop;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Meters;

import frc.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.button.CommandGenericHID;
import org.wpilib.command3.button.CommandJoystick;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import yams.commands3.swerve.SwerveInputStream;

/**
 * Button bindings shared by the teleop opmodes. Opmodes call {@link #bind} from their constructor, so the
 * bindings only exist while that opmode is selected.
 */
final class DriverButtons
{

  /**
   * Default speed scale when not boosting.
   */
  public static final double NORMAL_SPEED_SCALE = 0.5;
  /**
   * Boosted speed scale when the boost button is held.
   */
  public static final double BOOST_SPEED_SCALE  = 1.0;

  private DriverButtons()
  {
  }

  /**
   * Bind the shared driver buttons without speed boost (e.g. for demo mode).
   * <ul>
   *   <li>15 (hold): drive to a demo point with YAMS' driveToPose.</li>
   *   <li>14 (hold): lock the wheels in an X pattern so the robot cannot easily be pushed.</li>
   *   <li>13: zero the gyro.</li>
   * </ul>
   *
   * @param robot      The robot instance to control.
   * @param driverJoystick The driver controller created by the opmode.
   */
  static void bind(Robot robot, CommandJoystick driverJoystick)
  {
    CommandGenericHID  driverHID = driverJoystick.getHID();
    driverHID.button(15).whileTrue(robot.swerve.driveToPose(new Pose2d(Meters.of(3), Meters.of(3),
                                                                 Rotation2d.fromDegrees(180))));
    driverHID.button(14).whileTrue(robot.swerve.lockPose());
    driverHID.button(13).onTrue(robot.swerve.zeroGyro());
  }

  /**
   * Bind the shared driver buttons including speed boost for standard teleop opmodes.
   * <ul>
   *   <li>Trigger (hold): increase drive speed scale from 50% to 100%.</li>
   *   <li>15 (hold): drive to a demo point with YAMS' driveToPose.</li>
   *   <li>14 (hold): lock the wheels in an X pattern so the robot cannot easily be pushed.</li>
   *   <li>13: zero the gyro.</li>
   * </ul>
   *
   * @param robot       The robot instance to control.
   * @param driverJoystick The driver controller created by the opmode.
   * @param driveStream The swerve input stream of the opmode to boost.
   */
  static void bind(Robot robot, CommandJoystick driverJoystick, SwerveInputStream driveStream)
  {
    CommandGenericHID  driverHID = driverJoystick.getHID();
    bind(robot, driverJoystick);
    driverHID.button(2).whileTrue(robot.armMechanism.setAngle(Degrees.of(90.0)));

    // Drive the arm with a duty cycle while the left (X) or top (Y) face button is held., examples of set duty cycle below
    //robot.exampleController.faceLeft().whileTrue(robot.armMechanism.set(0.3));
    //robot.exampleController.faceUp().whileTrue(robot.armMechanism.set(-0.3));

    driverHID.button(1).whileTrue(
        Command.noRequirements(coroutine -> {
          driveStream.withScaleTranslation(BOOST_SPEED_SCALE)
                     .withScaleRotation(BOOST_SPEED_SCALE);
          while (true)
          {
            coroutine.yield();
          }
        }).whenCanceled(() -> driveStream.withScaleTranslation(NORMAL_SPEED_SCALE)
                                         .withScaleRotation(NORMAL_SPEED_SCALE))
               .named("Speed Boost")
    );
  }
}

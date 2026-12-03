package frc.robot.opmodes.teleop;

import frc.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.button.CommandGenericHID;
import org.wpilib.command3.button.CommandJoystick;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.driverstation.XboxController;
import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;
import yams.commands3.swerve.SwerveInputStream;

/**
 * Field relative drive where the right stick X spins the robot (right spins clockwise).
 *
 * <p>The left stick translates in every teleop opmode. See {@link DriverButtons} for the buttons they share.
 */
@Teleop(name = "Angular Velocity Control")
public class AngularVelocityTeleop implements OpMode
{
  private final SwerveInputStream     driveStream;

  private final CommandJoystick driverJoystick = new CommandJoystick(0);

  /**
   * Creates the teleop opmode. The OpModeRobot framework calls this when the opmode is selected on the driver station,
   * so the bindings below only exist while it is selected.
   *
   * @param robot The robot instance to control.
   */
  public AngularVelocityTeleop(Robot robot)
  {
    driveStream = SwerveInputStream.of(robot.swerve.getDrive(), () -> -driverJoystick.getY(), () -> -driverJoystick.getX())
        .withControllerRotationAxis(() -> -driverJoystick.getTwist())
        .withDeadband(0.05)
        .withScaleTranslation(DriverButtons.NORMAL_SPEED_SCALE)
        .withScaleRotation(DriverButtons.NORMAL_SPEED_SCALE)
        .withAllianceRelativeControl();

    Command driveCommand = robot.swerve.run(coroutine -> {
      while (true)
      {
        robot.swerve.drive(driveStream.get());
        coroutine.yield();
      }
    }).named("Drive Angular Velocity");

    RobotModeTriggers.teleop().whileTrue(driveCommand);
    DriverButtons.bind(robot, driverJoystick, driveStream);
  }
}

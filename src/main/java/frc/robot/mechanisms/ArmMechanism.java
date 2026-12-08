package frc.robot.mechanisms;

import java.util.Objects;
import java.util.function.Function;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.units.measure.Angle;
import yams.commands3.mechanisms.Arm;
import yams.core.mechanisms.config.ArmConfig;
import yams.core.motorcontrollers.SmartMotorController;

/**
 * Commands-v3 integration point for a YAMS arm.
 *
 * <p>The arm is deliberately left unconfigured until its motor and physical limits are known.
 * Configure it with a motor controller whose commands-v3 configuration is bound to the supplied
 * {@link Mechanism} owner.
 */
public final class ArmMechanism implements Mechanism
{

  private Arm arm;

  /**
   * Configure the YAMS arm. The factory receives this mechanism so its motor controller can be
   * created with a {@code SmartMotorControllerConfig} bound to the correct mechanism.
   *
   * @param config      Physical and control configuration for the arm.
   * @param motorFactory Creates the arm's motor controller for the supplied mechanism.
   */
  public void configure(ArmConfig config, Function<Mechanism, SmartMotorController> motorFactory)
  {
    if (arm != null)
    {
      throw new IllegalStateException("ARM is already configured");
    }

    Objects.requireNonNull(config, "config");
    Objects.requireNonNull(motorFactory, "motorFactory");
    SmartMotorController motor = Objects.requireNonNull(
        motorFactory.apply(this),
        "motorFactory returned no motor controller");
    arm = new Arm(config, motor);
  }

  /**
   * Set the arm to the given angle until the command is canceled.
   *
   * @param angle Target arm angle.
   * @return Command that continuously holds the target angle.
   */
  public Command setAngle(Angle angle)
  {
    return configuredArm().setAngle(angle);
  }

  /**
   * Move the arm to an angle and end once it remains within tolerance.
   *
   * @param angle     Target arm angle.
   * @param tolerance Allowed angular error.
   * @return Command that ends after reaching the target.
   */
  public Command runTo(Angle angle, Angle tolerance)
  {
    return configuredArm().runTo(angle, tolerance);
  }

  /**
   * Update YAMS telemetry. Call once per robot loop.
   */
  public void periodic()
  {
    if (arm != null)
    {
      arm.updateTelemetry();
    }
  }

  /**
   * Advance the YAMS arm simulation. Call once per simulation loop.
   */
  public void simulationPeriodic()
  {
    if (arm != null)
    {
      arm.simIterate();
    }
  }

  private Arm configuredArm()
  {
    if (arm == null)
    {
      throw new IllegalStateException("ARM has not been configured with motor and arm details");
    }
    return arm;
  }
}

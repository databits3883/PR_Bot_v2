package frc.robot;

import org.wpilib.hardware.bus.CANPort;

import com.revrobotics.spark.SparkLowLevel.MotorType;

public class Constants {

public static class ArmConstants 
  {
    // The CAN bus and ID of the arm's motor controller, and the type of motor it controls.
    public static final CANPort CAN_PORT = CANPort.CAN_S0;
    public static final int CAN_ID = 15;
    public static final MotorType MOTOR_TYPE = MotorType.kBrushless;

    public static final double CURRENT_LIMIT = 40.0; //amps
  }

}

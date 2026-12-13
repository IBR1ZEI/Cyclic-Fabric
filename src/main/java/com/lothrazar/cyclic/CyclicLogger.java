package com.lothrazar.cyclic;

import com.lothrazar.cyclic.lib.config.ModConfigSpec.BooleanValue;
import org.apache.logging.log4j.Logger;

/** 1.20.1 logger wrapper: info/debug output is gated by the logging.info config */
public class CyclicLogger {

  public static BooleanValue LOGINFO;
  private final Logger logger;

  public CyclicLogger(Logger logger) {
    this.logger = logger;
  }

  private static boolean infoEnabled() {
    return LOGINFO != null && LOGINFO.get();
  }

  public void error(String msg, Object... args) {
    logger.error(msg, args);
  }

  public void warn(String msg, Object... args) {
    logger.warn(msg, args);
  }

  public void info(String msg, Object... args) {
    //default for all releases is false to prevent spam-logs slipping out
    if (infoEnabled()) {
      logger.info(msg, args);
    }
  }

  public void debug(String msg, Object... args) {
    if (infoEnabled()) {
      logger.info(msg, args);
    }
  }
}

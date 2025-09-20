package ca.ns.navid.shx.ftp.comm.exception;

import java.io.IOException;

/**
 * @author Navid Sharifi <navid.shx@gmail.com>
 */
public class FTPFailedException extends IOException {

  public FTPFailedException(String message) {
    super(message);
  }

  public FTPFailedException(String message, Throwable cause) {
    super(message, cause);
  }
}
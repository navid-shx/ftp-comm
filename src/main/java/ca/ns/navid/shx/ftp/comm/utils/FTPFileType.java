package ca.ns.navid.shx.ftp.comm.utils;

import org.apache.commons.net.ftp.FTP;

public enum FTPFileType {

  /***
   * A constant used to indicate the file(s) being transferred should
   * be treated as ASCII.  This is the default file type.  All constants
   * ending in <code>FILE_TYPE</code> are used to indicate file types.
   ***/
  ASCII_FILE_TYPE(FTP.ASCII_FILE_TYPE),

  /***
   * A constant used to indicate the file(s) being transferred should
   * be treated as EBCDIC.  Note however that there are several different
   * EBCDIC formats.  All constants ending in <code>FILE_TYPE</code>
   * are used to indicate file types.
   ***/
  EBCDIC_FILE_TYPE(FTP.EBCDIC_FILE_TYPE),


  /***
   * A constant used to indicate the file(s) being transferred should
   * be treated as a binary image, i.e., no translations should be
   * performed.  All constants ending in <code>FILE_TYPE</code> are used to
   * indicate file types.
   ***/
  BINARY_FILE_TYPE(FTP.BINARY_FILE_TYPE),

  /***
   * A constant used to indicate the file(s) being transferred should
   * be treated as a local type.  All constants ending in
   * <code>FILE_TYPE</code> are used to indicate file types.
   ***/
  LOCAL_FILE_TYPE(FTP.LOCAL_FILE_TYPE),

  /***
   * A constant used for text files to indicate a non-print text format.
   * This is the default format.
   * All constants ending in <code>TEXT_FORMAT</code> are used to indicate
   * text formatting for text transfers (both ASCII and EBCDIC).
   ***/
  NON_PRINT_TEXT_FORMAT(FTP.NON_PRINT_TEXT_FORMAT),

  /***
   * A constant used to indicate a text file contains format vertical format
   * control characters.
   * All constants ending in <code>TEXT_FORMAT</code> are used to indicate
   * text formatting for text transfers (both ASCII and EBCDIC).
   ***/
  TELNET_TEXT_FORMAT(FTP.TELNET_TEXT_FORMAT),

  /***
   * A constant used to indicate a text file contains ASA vertical format
   * control characters.
   * All constants ending in <code>TEXT_FORMAT</code> are used to indicate
   * text formatting for text transfers (both ASCII and EBCDIC).
   ***/
  CARRIAGE_CONTROL_TEXT_FORMAT(FTP.CARRIAGE_CONTROL_TEXT_FORMAT),

  /***
   * A constant used to indicate a file is to be treated as a continuous
   * sequence of bytes.  This is the default structure.  All constants ending
   * in <code>_STRUCTURE</code> are used to indicate file structure for
   * file transfers.
   ***/
  FILE_STRUCTURE(FTP.FILE_STRUCTURE),

  /***
   * A constant used to indicate a file is to be treated as a sequence
   * of records.  All constants ending in <code>_STRUCTURE</code>
   * are used to indicate file structure for file transfers.
   ***/
  RECORD_STRUCTURE(FTP.RECORD_STRUCTURE),

  /***
   * A constant used to indicate a file is to be treated as a set of
   * independent indexed pages.  All constants ending in
   * <code>_STRUCTURE</code> are used to indicate file structure for file
   * transfers.
   ***/
  PAGE_STRUCTURE(FTP.PAGE_STRUCTURE),

  /***
   * A constant used to indicate a file is to be transferred as a stream
   * of bytes.  This is the default transfer mode.  All constants ending
   * in <code>TRANSFER_MODE</code> are used to indicate file transfer
   * modes.
   ***/
  STREAM_TRANSFER_MODE(FTP.STREAM_TRANSFER_MODE),

  /***
   * A constant used to indicate a file is to be transferred as a series
   * of blocks.  All constants ending in <code>TRANSFER_MODE</code> are used
   * to indicate file transfer modes.
   ***/
  BLOCK_TRANSFER_MODE(FTP.BLOCK_TRANSFER_MODE),

  /***
   * A constant used to indicate a file is to be transferred as FTP
   * compressed data.  All constants ending in <code>TRANSFER_MODE</code>
   * are used to indicate file transfer modes.
   ***/
  COMPRESSED_TRANSFER_MODE(FTP.COMPRESSED_TRANSFER_MODE);


  private int type;

  private FTPFileType(int type) {
    this.type = type;
  }

  public int getType() {
    return type;
  }
}

package ca.ns.navid.shx.ftp.comm.utils;

import java.nio.file.Path;
import java.util.List;

import ca.ns.navid.shx.ftp.comm.exception.FTPFailedException;
import org.apache.commons.net.ftp.FTPFile;

/**
 * @author Navid Sharifi <navid.shx@gmail.com>
 */
public interface FTPServices extends AutoCloseable {

  public boolean isFtpReady();

  public List<FTPFile> list(String ftpDir) throws FTPFailedException;

  public Path download(String ftpFile, Path localDir) throws FTPFailedException;

  public Path download(String ftpFile, Path localDir, FTPFileType fileType) throws FTPFailedException;

  public void upload(String ftpDir, Path localFile) throws FTPFailedException;

  public void upload(String ftpDir, Path localFile, FTPFileType fileType) throws FTPFailedException;

  public void move(String ftpSrcFile, String ftpDestFile) throws FTPFailedException;

  public void createDirectory(String dirPath) throws FTPFailedException;

  @Override
  void close() throws Exception;
}
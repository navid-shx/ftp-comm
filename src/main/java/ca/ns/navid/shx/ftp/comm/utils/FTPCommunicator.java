package ca.ns.navid.shx.ftp.comm.utils;

import ca.ns.navid.shx.ftp.comm.exception.FTPFailedException;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * This class communicates with an FTP server
 *
 * @author Navid Sharifi <navid.shx@gmail.com>
 * @see FTP
 * @see FTPClient
 * @see FTPFile
 */
public class FTPCommunicator implements FTPServices {

    //FTP System parameters, do not change or remove these
    private static final int BUFFER_SIZE = 1024 * 1024;
    private static final int DEFAULT_TIMEOUT = 10 * 1000;
    private static final int DATA_TIMEOUT = 10 * 1000;
    private static final int CONNECT_TIMEOUT = 10 * 1000;
    private static final long KEEP_ALIVE_TIMEOUT = 5;
    private static final int KEEP_ALIVE_REPLY_TIMEOUT = 5;

    //Required parameters
    private String host;
    private String username;

    //Optional parameters
    private String password;
    private Mode mode;

    //Internal parameter
    private FTPClient client;

    private FTPCommunicator(FTPCommunicatorBuilder builder) {
        this.host = builder.host;
        this.username = builder.username;
        this.password = builder.password;
        this.mode = builder.mode;
    }

    public static class FTPCommunicatorBuilder {
        //Required parameters
        private String host;
        private String username;

        //Optional parameters
        private String password = StringUtils.EMPTY;
        private Mode mode = Mode.PASSIVE;

        public FTPCommunicatorBuilder(String host, String username) {
            this.host = host;
            this.username = username;
        }

        public FTPCommunicatorBuilder setPassword(String password) {
            this.password = password;
            return this;
        }

        public FTPCommunicatorBuilder setMode(Mode mode) {
            this.mode = mode;
            return this;
        }

        public FTPCommunicator build() {
            FTPCommunicator communicator = new FTPCommunicator(this);
            communicator.client = new FTPClient();
            communicator.client.setBufferSize(BUFFER_SIZE);

            if (this.mode == Mode.ACTIVE) {
                communicator.client.enterLocalActiveMode();
            } else {
                communicator.client.enterLocalPassiveMode();
            }

            //Setting Time Out
            communicator.client.setDefaultTimeout(DEFAULT_TIMEOUT);
            communicator.client.setDataTimeout(Duration.ofMillis(DATA_TIMEOUT));
            communicator.client.setConnectTimeout(CONNECT_TIMEOUT);
            communicator.client.setControlKeepAliveTimeout(Duration.ofMillis(KEEP_ALIVE_TIMEOUT));
            communicator.client.setControlKeepAliveReplyTimeout(Duration.ofMillis(KEEP_ALIVE_REPLY_TIMEOUT));

            return communicator;
        }
    }

    /**
     * Checks the state of FTP server to be ready or not.
     *
     * @return true if we are connected, login to FTP server and socket to be available.
     */
    @Override
    public boolean isFtpReady() {

        try {
            this.connectToFtp();
            return true;
        } catch (FTPFailedException _) {
            return false;
        }
    }

    /**
     * List files from a specific path on FTP server. (Not directories only files)
     *
     * @return A list of {@link FTPFile}
     * <p>Note: an object of {@link FTPFile} is just a pointer contains information of a specific FTP
     * file not its content.
     */
    @Override
    public List<FTPFile> list(String ftpDir) throws FTPFailedException {

        try {

            this.connectToFtp();
            this.changeDirectory(ftpDir);
            List<FTPFile> files = new ArrayList<>();

            for (FTPFile file : this.client.listFiles()) {

                if (file != null && file.isFile()) {
                    files.add(file);
                }

            }

            return files;

        } catch (IOException e) {
            String message = String.format("Failed obtaining list of files from '%s' on FTP server.", ftpDir);
            throw new FTPFailedException(message, e);
        }
    }

    @Override
    public Path download(String ftpFile, Path localDir) throws FTPFailedException {
        return this.download(ftpFile, localDir, FTPFileType.BINARY_FILE_TYPE);
    }

    /**
     * Download a file from a specific path on FTP server and save it as a local file.
     */
    @Override
    public Path download(String ftpFile, Path localDir, FTPFileType fileType) throws FTPFailedException {

        String fileName = FilenameUtils.getName(ftpFile);
        Path localFile = Paths.get(localDir.toString(), fileName);

        try (BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(localFile))) {

            this.connectToFtp();
            this.prepareFileType(fileType);
            this.changeDirectory(FilenameUtils.getFullPathNoEndSeparator(ftpFile));

            if (this.existsOnCurrentWorkingDir(ftpFile)) {

                if (!this.client.retrieveFile(fileName, out)) {
                    throw new FTPFailedException(String.format("Failed downloading file '%S' from FTP server : FTP server does not permit.", ftpFile));
                }

                return localFile;

            } else {
                throw new FTPFailedException(String.format("Failed downloading file '%s' from FTP server : file does not exist on FTP server.", ftpFile));
            }
        } catch (IOException e) {
            String message = String.format("Failed downloading file '%s' from FTP server", ftpFile);
            throw new FTPFailedException(message, e);
        }
    }

    @Override
    public void upload(String ftpDir, Path localFile) throws FTPFailedException {
        this.upload(ftpDir, localFile, FTPFileType.BINARY_FILE_TYPE);
    }

    /**
     * Upload a local file to a specific path on FTP server.
     */
    @Override
    public void upload(String ftpDir, Path localFile, FTPFileType fileType) throws FTPFailedException {

        try (BufferedInputStream in = new BufferedInputStream(Files.newInputStream(localFile))) {

            this.connectToFtp();
            this.prepareFileType(fileType);
            this.changeDirectory(ftpDir);

            if (!this.client.storeFile(localFile.getFileName().toString(), in)) {
                String message = String.format("Failed uploading local file '%s' to FTP server on '%s' :FTP server does not permit.", localFile.getFileName(), ftpDir + localFile.getFileName());
                throw new FTPFailedException(message);
            }
        } catch (IOException e) {
            String message = String.format("Failed uploading local file '%s' to FTP server on '%s'", localFile.getFileName(), ftpDir + localFile.getFileName());
            throw new FTPFailedException(
                    message, e);
        }
    }

    /**
     * Move a FTP file on FTP server. the moving strategy is same as Linux file system (mv command)
     * not like rename in Windows.
     */
    @Override
    public void move(String ftpSrcFile, String ftpDestFile) throws FTPFailedException {

        try {

            this.connectToFtp();
            this.changeDirectory(FilenameUtils.getFullPathNoEndSeparator(ftpSrcFile));

            if (this.existsOnCurrentWorkingDir(ftpSrcFile)) {

                if (!this.client.rename(ftpSrcFile, ftpDestFile)) {

                    final String message = String.format("Failed in moving file: '%s to '%s' on FTP server : FTP server does not permit or incorrect destination path.", ftpSrcFile, ftpDestFile);
                    throw new FTPFailedException(message);
                }
            } else {
                String message = String.format("Failed in moving file: '%s' to '%s' on FTP server : source file does not exist on FTP server.", ftpSrcFile, ftpDestFile);
                throw new FTPFailedException(message);
            }
        } catch (IOException e) {
            throw new FTPFailedException(
                    "Failed in moving file: \"" + ftpSrcFile + "\" to \"" + ftpDestFile + "\" on FTP server", e);
        }
    }

    @Override
    public void createDirectory(String dirPath) throws FTPFailedException {

        String parent = FilenameUtils.getPathNoEndSeparator(dirPath);
        String newDir = FilenameUtils.getBaseName(dirPath);
        this.connectToFtp();
        this.changeDirectory(parent);
        boolean makeDir;

        try {
            makeDir = this.client.makeDirectory(newDir);
        } catch (IOException e) {
            String message = String.format("Failed to create directory: '%s'", dirPath);
            throw new FTPFailedException(message, e);
        }

        if (!makeDir) {
            String message = String.format("Failed to create directory: '%s' permission denied or incorrect requested path", dirPath);
            throw new FTPFailedException(message);
        }
    }

    /**
     * Logout, disconnect and close the socket automatically if we are connected to FTP server before
     * garbage collector tries to clean it.
     */
    @Override
    public void close() throws IOException {

        this.client.logout();
        this.client.disconnect();
    }

    private void connectToFtp() throws FTPFailedException {

        try {
            this.client.connect(this.host);
        } catch (IOException e) {
            String message = String.format("Failed connecting to FTP server: '%s'", this.host);
            throw new FTPFailedException(message, e);
        }

        boolean login;

        try {
            login = this.client.login(this.username, this.password);
        } catch (IOException e) {
            String message = String.format("Failed to login to FTP server: '%s'", this.host);
            throw new FTPFailedException(message, e);
        }

        if (!login) {
            String message = String.format("Failed to login to FTP server: '%s' permission denied or incorrect username and password.", this.host);
            throw new FTPFailedException(message);
        }
    }

    private void prepareFileType(FTPFileType fileType) throws IOException {

        if (!this.client.setFileType(fileType.getType())) {
            String message = String.format("Failed setting FTP file type to: '%s', FTP server does not permit or incorrect type.", fileType);
            throw new FTPFailedException(message);
        }
    }

    private void changeDirectory(String path) throws FTPFailedException {

        boolean changed;

        try {
            changed = this.client.changeWorkingDirectory(path);
        } catch (IOException e) {
            String message = String.format("Failed changing directory to: '%s'", path);
            throw new FTPFailedException(message, e);
        }

        if (!changed) {
            String message = String.format("Failed to change directory to: '%s' permission denied or directory does not exist.", path);
            throw new FTPFailedException(message);
        }
    }

    private boolean existsOnCurrentWorkingDir(String ftpFile) throws IOException {

        for (FTPFile file : this.client.listFiles()) {

            if (file != null && file.isFile() && file.getName().equals(FilenameUtils.getName(ftpFile))) {
                return true;
            }
        }

        return false;
    }

    public String getHost() {
        return host;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Mode getMode() {
        return mode;
    }

    @Override
    public String toString() {
        return "FTPCommunicator{" +
                "host='" + host + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", mode=" + mode +
                '}';
    }
}
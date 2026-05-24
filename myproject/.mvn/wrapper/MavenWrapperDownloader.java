import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.Properties;

public class MavenWrapperDownloader {
    private static final String DEFAULT_DOWNLOAD_URL =
            "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar";

    public static void main(String[] args) throws Exception {
        File baseDirectory = new File(args.length > 0 ? args[0] : ".");
        File propertiesFile = new File(baseDirectory, ".mvn/wrapper/maven-wrapper.properties");
        String wrapperUrl = readWrapperUrl(propertiesFile);
        File wrapperJar = new File(baseDirectory, ".mvn/wrapper/maven-wrapper.jar");
        download(wrapperUrl, wrapperJar);
    }

    private static String readWrapperUrl(File propertiesFile) throws IOException {
        if (!propertiesFile.exists()) {
            return DEFAULT_DOWNLOAD_URL;
        }

        Properties properties = new Properties();
        try (InputStream inputStream = java.nio.file.Files.newInputStream(propertiesFile.toPath())) {
            properties.load(inputStream);
        }
        return properties.getProperty("wrapperUrl", DEFAULT_DOWNLOAD_URL);
    }

    private static void download(String url, File destination) throws IOException {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (ReadableByteChannel channel = Channels.newChannel(new URL(url).openStream());
             FileOutputStream outputStream = new FileOutputStream(destination)) {
            outputStream.getChannel().transferFrom(channel, 0, Long.MAX_VALUE);
        }
    }
}

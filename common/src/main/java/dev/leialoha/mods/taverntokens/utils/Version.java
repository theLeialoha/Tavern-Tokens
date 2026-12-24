package dev.leialoha.mods.taverntokens.utils;

import java.io.Serializable;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.Nullable;

public class Version implements Serializable, Comparable<Version> {

    protected static final long serialVersionUID = 6924978978242282L;

    private final Integer[] version = new Integer[3];
    @Nullable private String post;

    private transient Supplier<String> supplier;
    private transient boolean isFinalized = false;

    private Version(Supplier<String> versionSupplier) {
        this.supplier = versionSupplier;
    }

    private Version(int[] version, @Nullable String post) {
        if (version.length < 1 || version.length > 3)
            throw new IllegalArgumentException("Versions must have a minimum of 2 and a maximum of 3 numbers (" + version.length + " numbers given)");
        for (int i = 0; i < version.length; i++)
            this.version[i] = version[i];
        this.post = post;
        this.isFinalized = true;
    }

    public final static Pattern versionPattern = Pattern.compile("(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:-(.*))?");

    public static Version of(String version) {
        int[] versionInts = new int[3];
        String post;

        final Matcher m = versionPattern.matcher(version.trim());
        if (!m.matches())
            throw new IllegalArgumentException("'" + version + "' is not a valid version string");
        for (int i = 0; i < 3; i++) {
            if (m.group(i + 1) != null)
                versionInts[i] = Integer.parseInt(m.group(i + 1));
        }
        post = m.group(4);

        return new Version(versionInts, post);
    }

    public static Version of(Supplier<String> supplier) {
        return new Version(supplier);
    }

    @Override
    public boolean equals(Object obj) {
        if (!isFinalized) makeFinal();
        if (this == obj) return true;
        if (obj instanceof Version version)
            return compareTo(version) == 0;
        return false;
    }

    @Override
    public int compareTo(Version other) {
        if (!isFinalized) makeFinal();
        if (other == null) return 1;

        for (int i = 0; i < version.length; i++) {
            if (get(i) > other.get(i)) return 1;
            if (get(i) < other.get(i)) return -1;
        }

        if (post == null) return other.post == null ? 0 : 1;
        return other.post == null ? -1 : post.compareTo(other.post);
    }
    
    private int get(int i) {
        if (!isFinalized) makeFinal();
        return version[i] == null ? 0 : version[i];
    }

    public boolean isSmallerThan(final Version other) {
        if (!isFinalized) makeFinal();
        return compareTo(other) < 0;
    }
    
    public boolean isLargerThan(final Version other) {
        if (!isFinalized) makeFinal();
        return compareTo(other) > 0;
    }

    public boolean isStable() {
        if (!isFinalized) makeFinal();
        return post == null;
    }
    
    public int getMajor() {
        if (!isFinalized) makeFinal();
        return version[0];
    }
    
    public int getMinor() {
        if (!isFinalized) makeFinal();
        return version[1];
    }
    
    public int getRevision() {
        if (!isFinalized) makeFinal();
        return version[2] == null ? 0 : version[2];
    }
    
    private void makeFinal() {
        String versionStr = supplier.get();

        final Matcher m = versionPattern.matcher(versionStr.trim());
        if (!m.matches())
            throw new IllegalArgumentException("'" + versionStr + "' is not a valid version string");
        for (int i = 0; i < 3; i++) {
            if (m.group(i + 1) != null)
                version[i] = Integer.parseInt(m.group(i + 1));
        }
        this.post = m.group(4);
    }

    @Override
    public String toString() {
        if (!isFinalized) makeFinal();
        return version[0] + "." + version[1] + (version[2] == null ? "" : "." + version[2]) + (post == null ? "" : "-" + post);
    }
    
    public static int compare(final String v1, final String v2) {
        return Version.of(v1).compareTo(Version.of(v2));
    }

}

package io.github.sappy.word.serializer;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.CRC32;

/**
 * 引擎序列化器
 * 
 * 支持将敏感词列表序列化为二进制格式，实现快速加载
 */
public class EngineSerializer {

    private static final int VERSION = 1;
    private static final int MAGIC = 0x53415050; // "SAPP"

    /**
     * 序列化敏感词列表到字节数组
     */
    public byte[] serialize(Collection<String> words) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        // 写入魔数
        dos.writeInt(MAGIC);
        
        // 写入版本
        dos.writeInt(VERSION);
        
        // 写入词数量
        dos.writeInt(words.size());
        
        // 写入每个词
        for (String word : words) {
            dos.writeUTF(word);
        }
        
        dos.flush();
        byte[] data = baos.toByteArray();
        
        // 计算并追加校验和
        CRC32 crc = new CRC32();
        crc.update(data);
        long checksum = crc.getValue();
        
        ByteArrayOutputStream finalBaos = new ByteArrayOutputStream();
        finalBaos.write(data);
        DataOutputStream finalDos = new DataOutputStream(finalBaos);
        finalDos.writeLong(checksum);
        finalDos.flush();
        
        return finalBaos.toByteArray();
    }

    /**
     * 从字节数组反序列化敏感词列表
     */
    public Set<String> deserialize(byte[] data) throws IOException {
        if (data.length < 8) {
            throw new IOException("Invalid data: too short");
        }
        
        // 验证校验和
        byte[] payload = new byte[data.length - 8];
        System.arraycopy(data, 0, payload, 0, payload.length);
        
        CRC32 crc = new CRC32();
        crc.update(payload);
        long expectedChecksum = crc.getValue();
        
        ByteArrayInputStream checksumBais = new ByteArrayInputStream(data, data.length - 8, 8);
        DataInputStream checksumDis = new DataInputStream(checksumBais);
        long actualChecksum = checksumDis.readLong();
        
        if (expectedChecksum != actualChecksum) {
            throw new IOException("Checksum verification failed");
        }
        
        // 读取数据
        ByteArrayInputStream bais = new ByteArrayInputStream(payload);
        DataInputStream dis = new DataInputStream(bais);
        
        // 验证魔数
        int magic = dis.readInt();
        if (magic != MAGIC) {
            throw new IOException("Invalid magic number");
        }
        
        // 验证版本
        int version = dis.readInt();
        if (version != VERSION) {
            throw new IOException("Unsupported version: " + version);
        }
        
        // 读取词数量
        int count = dis.readInt();
        
        // 读取词
        Set<String> words = new HashSet<>();
        for (int i = 0; i < count; i++) {
            words.add(dis.readUTF());
        }
        
        return words;
    }

    /**
     * 序列化到文件
     */
    public void serializeToFile(Collection<String> words, Path path) throws IOException {
        byte[] data = serialize(words);
        Files.write(path, data);
    }

    /**
     * 从文件反序列化
     */
    public Set<String> deserializeFromFile(Path path) throws IOException {
        byte[] data = Files.readAllBytes(path);
        return deserialize(data);
    }

    /**
     * 序列化到输出流
     */
    public void serializeToStream(Collection<String> words, OutputStream os) throws IOException {
        byte[] data = serialize(words);
        os.write(data);
        os.flush();
    }

    /**
     * 从输入流反序列化
     */
    public Set<String> deserializeFromStream(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int len;
        while ((len = is.read(buffer)) != -1) {
            baos.write(buffer, 0, len);
        }
        return deserialize(baos.toByteArray());
    }
}

package pt.forensics;

import pt.forensics.carver.FileSignature;
import pt.forensics.carver.RecoveredFile;
import pt.forensics.carver.SignatureCarver;
import pt.forensics.io.DiskImage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception{
        Path originalPhoto = Path.of("original.jpg");
        Path fakeDisk = Path.of("disco_teste.bin");

        byte[] emptySector = new byte[4096];
        Files.write(fakeDisk, emptySector);
        Files.write(fakeDisk, Files.readAllBytes(originalPhoto), StandardOpenOption.APPEND);
        Files.write(fakeDisk, emptySector, StandardOpenOption.APPEND);

        SignatureCarver carver = new SignatureCarver(FileSignature.defaultSignatures());

        long startTime = System.currentTimeMillis();
        try (DiskImage disk = new DiskImage(fakeDisk)) {
            List<RecoveredFile> found = carver.carver(disk);
            long elapsed = System.currentTimeMillis() - startTime;

            System.out.println("Ficheiro encontrados: " + found.size() + " (em " + elapsed + " ms)");

            for(int i = 0; i < found.size(); i++){
                RecoveredFile file = found.get(i);
                Path out = Path.of("recuperada_" + i + "." + file.extension());
                file.saveTo(disk, out);
                System.out.printf("Recuperado: %s (%d bytes) [offset %d -> %d]%n",
                        out, file.size(), file.startOffset(), file.endOffset());
            }
        }
    }
}

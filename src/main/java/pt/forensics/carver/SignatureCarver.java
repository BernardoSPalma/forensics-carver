package pt.forensics.carver;

import pt.forensics.io.DiskImage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SignatureCarver {

    private final List<FileSignature> signatures;

    public SignatureCarver(List<FileSignature> list){
        this.signatures = new ArrayList<>(list);
    }

    private boolean matchesAt(DiskImage disk, long offset, byte[] pattern) throws IOException {
        if(offset + pattern.length > disk.size()) return false;
        byte[] diskBytes = disk.readBytes(offset, pattern.length);
        return Arrays.equals(diskBytes, pattern);
    }

    public List<RecoveredFile> carver(DiskImage disk) throws IOException{
        List<RecoveredFile> result = new ArrayList<>();
        long diskSize = disk.size();
        for(long offset = 0; offset < diskSize; offset++){
            for(FileSignature sig : signatures){
                if(matchesAt(disk, offset, sig.header())){
                   long startOffset = offset;
                   for(long searchOffset = offset + sig.header().length ; searchOffset < diskSize; searchOffset++){
                        if(matchesAt(disk, searchOffset, sig.footer())){
                            long endOffset = searchOffset + sig.footer().length;
                            result.add(new RecoveredFile(sig.extension(), startOffset, endOffset));
                            offset = endOffset - 1;
                            break;
                        }
                   }
                   break;
                }
            }
        }
        return result;
    }
}

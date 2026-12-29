package cn.digi;

import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

final class Photo {
    private Photo() {}

    static byte[] read(MultipartFile file) {
        if(file==null || file.isEmpty()) return null;
        if(file.getSize()>5*1024*1024) throw new ResponseStatusException(BAD_REQUEST);
        try(var input=new MemoryCacheImageInputStream(file.getInputStream())) {
            var readers=ImageIO.getImageReaders(input);
            if(!readers.hasNext()) throw new IOException();
            var reader=readers.next();
            try {
                String type=reader.getFormatName();
                if(!type.equalsIgnoreCase("jpeg") && !type.equalsIgnoreCase("png")) throw new IOException();
                reader.setInput(input);
                int w=reader.getWidth(0), h=reader.getHeight(0);
                if(w<=0 || h<=0 || (long)w*h>16000000 || Math.max(w,h)>10000) throw new IOException();
                double scale=Math.min(1.0,1800.0/Math.max(w,h));
                var result=new BufferedImage(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)),BufferedImage.TYPE_INT_RGB);
                var g=result.createGraphics();
                try {
                    g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.drawImage(reader.read(0),0,0,result.getWidth(),result.getHeight(),java.awt.Color.WHITE,null);
                } finally { g.dispose(); }
                var out=new ByteArrayOutputStream();
                ImageIO.write(result,"jpeg",out);
                return out.toByteArray();
            } finally { reader.dispose(); }
        } catch(IOException | IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST);
        }
    }
}

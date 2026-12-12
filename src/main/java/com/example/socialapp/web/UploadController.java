package com.example.socialapp.web;
import com.example.socialapp.model.AppUser; import com.example.socialapp.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.MediaType; import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*; import java.util.*;
@RestController @RequestMapping("/api")
public class UploadController {
 private final UserRepository users; private final Path root;
 public UploadController(UserRepository u,@Value("${app.uploads.dir}") String dir)throws Exception{users=u;root=Paths.get(dir).toAbsolutePath().normalize();Files.createDirectories(root);}
 @PostMapping(value="/me/avatar",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public Map<String,String> avatar(Authentication a,@RequestParam MultipartFile file)throws Exception{
  if(file.isEmpty()||file.getSize()>5_000_000)throw new IllegalArgumentException("Choose an image under 5 MB");
  String type=file.getContentType();if(type==null||!Set.of("image/jpeg","image/png","image/webp","image/gif").contains(type))throw new IllegalArgumentException("Unsupported image type");
  String ext=switch(type){case "image/jpeg"->".jpg";case "image/png"->".png";case "image/webp"->".webp";default->".gif";};
  String name=UUID.randomUUID()+ext;Path target=root.resolve(name).normalize();if(!target.startsWith(root))throw new SecurityException("Invalid path");
  file.transferTo(target);AppUser u=users.findByUsername(a.getName()).orElseThrow();u.setAvatarPath("/uploads/"+name);users.save(u);return Map.of("avatarPath",u.getAvatarPath());
 }
}

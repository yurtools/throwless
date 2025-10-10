package io.github.yurtools.throwless;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static io.github.yurtools.throwless.Throwless.supply;

public class ReturnTest {

    public static class ApplicationException extends Exception{
        public ApplicationException(Throwable e){ super(e);}
    }

    @Test
    public void test() {
        List<String> files = List.of("file1.txt", "a\u0000b", "file3.txt");
        AtomicInteger handledFiles = new AtomicInteger(0);
        Set<String> missingFiles = new HashSet<>();
        Set<String> badFileName = new HashSet<>();
        AtomicBoolean exceptions = new AtomicBoolean(false);

        Map<String, Long> collect = files.stream().collect(Collectors.toMap(
                s -> s,
                s -> {
                    try {
                        return Files.size(Paths.get(s));
                    } catch (NoSuchFileException e) {
                        exceptions.set(true); missingFiles.add(s);  return -1L;
                    } catch (InvalidPathException e) {
                        exceptions.set(true);  badFileName.add(s); return -2L;
                    } catch (Exception e) {
                        exceptions.set(true); throw new RuntimeException(e);
                    }
                    finally{
                        handledFiles.incrementAndGet();
                    }}));

        System.out.println(collect);
        System.out.println(badFileName);
        System.out.println(missingFiles);

    }

    @Test
    public void testThrowless(){
        try{
            extracted();
        }
        catch(ApplicationException e){
            e.printStackTrace();
        }
    }

    private static void extracted() throws ApplicationException {
        List<String> files = List.of("file1.txt", "a\u0000b", "file3.txt");
        Set<String> missingFiles = new HashSet<>();
        Set<String> badFileName = new HashSet<>();
        AtomicBoolean exceptions = new AtomicBoolean(false);
        AtomicInteger handledFiles = new AtomicInteger(0);

        Map<String, Long> collect =  files.stream().collect(Collectors.toMap(
                s -> s,
                s -> supply(() -> Files.size(Paths.get(s)))
//                        .recover(() -> { missingFiles.add(s);  return -1L; }, NoSuchFileException.class)
//                        .recover(() -> { badFileName.add(s); return -2L;}, InvalidPathException.class)
                        .beforeCatch((t) -> exceptions.set(true))
                        .mapException(ApplicationException::new)
                        .onFinally(handledFiles::incrementAndGet)
                        .build()));

        System.out.println(collect);
        System.out.println(badFileName);
        System.out.println(missingFiles);
    }


}

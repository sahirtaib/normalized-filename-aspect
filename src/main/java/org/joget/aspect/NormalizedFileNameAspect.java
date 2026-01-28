package org.joget.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import java.text.Normalizer;
import java.net.URLDecoder;

@Aspect
public class NormalizedFileNameAspect {

    @Pointcut("execution(public static String org.joget.commons.util.SecurityUtil.normalizedFileName(..))")
    public void normalizedFileName() {}

    @Around("normalizedFileName()")
    public Object aroundNormalizedFileName(ProceedingJoinPoint pjp) throws Throwable {
        // get params: [filename]
        Object[] args = pjp.getArgs();
        String filename = (String) args[0];

        // 1. Only decode if the string is actually percent-encoded.
        // Regex checks if the string contains a '%' followed by two hex characters
        String decoded = filename;
        if (filename.matches(".*%[0-9a-fA-F]{2}.*")) {
            decoded = URLDecoder.decode(filename, "UTF-8");
        }

        // 2. Use Form.NFC to preserve the distinction between fullwidth and standard chars
        String normalized = Normalizer.normalize(decoded, Normalizer.Form.NFC);

        // Continue with original method logic
        // 3. Security check to prevent directory traversal
        if (normalized.contains("../") || normalized.contains("..\\")) {
            throw new SecurityException("Invalid filename " + normalized);
        }
        
        //handle for commonly used chinese colon char
        if (filename.contains("：")) {
            normalized = normalized.replaceAll(":", "：");
        }

        return normalized;
    }
}
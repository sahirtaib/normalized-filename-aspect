# Normalized Filename AOP Plugin

## Overview

This AOP plugin provides an [AspectJ](https://www.eclipse.org/aspectj/) aspect that intercepts and fixes the `org.joget.commons.util.SecurityUtil.normalizedFileName()` method which was unable to normalize filename containing **[fullwidth](https://www.compart.com/en/unicode/block/U+FF00) characters**.

## Features

- **URL Decoding**: Automatically decodes [percent-encoded](https://www.w3schools.com/tags/ref_urlencode.ASP#midcontentadcontainer) filenames (e.g., `file%20name.txt` → `file name.txt`)
- **Unicode Normalization**: Applies NFC (Canonical Decomposition, followed by Canonical Composition) normalization to handle various Unicode representations consistently
- **Directory Traversal Prevention**: Blocks filenames containing `../` or `..\` sequences to prevent path traversal attacks
- **Character Handling**: Properly handles special characters including fullwidth Chinese colons (`：`)
- **Security**: Uses AspectJ around-advice to intercept and validate all filename operations transparently

## Minimum Requirements

- Joget DX 8
- Java 11

## Build and Deployment Instructions

1. **Build the jar file with `mvn clean install`.**

2. **Copy the `target/normalized-filename-aspect-{version}.jar` file into `tomcat/webapps/jw/WEB-INF/lib`.**

3. **Restart Joget/Tomcat**

## Runtime Testing

### Test Case 1: URL-Encoded Filenames
1. Upload or reference a file with URL-encoded characters in its filename
2. Example: `document%20v2.pdf` should be normalized to `document v2.pdf`
3. Verify the file is accessible and processed correctly in the Joget UI

### Test Case 2: Unicode Characters
1. Upload files with Unicode characters (accented letters, non-Latin scripts)
2. Example: `rapport_café.docx` or `档案_2024.txt` (Chinese characters)
3. Verify filenames are normalized consistently and files are retrievable

### Test Case 3: Directory Traversal Protection
1. Attempt to upload or reference a file with path traversal sequences
2. Example filename attempts: `../../../etc/passwd` or `..\..\windows\system32\config`
3. **Expected Result**: The operation should fail with a SecurityException
4. Check Joget system logs for error message: `Invalid filename`

### Test Case 4: Chinese Colon Character Handling
1. Upload a file with a fullwidth Chinese colon character
2. Example: `file：name.txt` (using fullwidth colon U+FF1A instead of standard `:`)
3. Verify the filename is properly normalized and the file is stored correctly

### Verification Steps

- **Monitor File Operations**: Upload test files and observe that filenames appear normalized in the Joget UI
- **Test Security**: Confirm that malicious filenames are rejected and logged as SecurityExceptions

## Troubleshooting

- **Aspect Not Applied**: Ensure the JAR is placed in the correct `WEB-INF/lib` directory and Tomcat is restarted
- **ClassNotFound Errors**: Verify AspectJ runtime dependencies are available in the classpath
- **Filename Processing Issues**: Check Joget system logs for security or normalization errors

## License

This software is provided as-is without warranty. No liability is assumed for any damages resulting from the use of this plugin.
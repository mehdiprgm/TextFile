
# 😸 TextFile

`TextFile` is a simple and practical Java utility for working with text files.  
It provides an easy API for common file operations like reading, writing, searching, replacing, counting content, truncating lines, removing empty lines, and even generating a simple line-by-line diff between two files.

This library is designed for developers who want to work with text files without repeatedly writing low-level `java.nio.file` boilerplate code.

## Features

- Read the entire file, the first line, or the last line
- Read a specific range of lines
- Write or append text content
- Search text with support for:
    - case-sensitive search
    - case-insensitive search
    - whole-word matching
- Replace text content in a file
- Count file statistics such as:
    - total lines
    - empty lines
    - total words
    - total characters
- Truncate a file and keep only the last N lines
- Remove empty lines from a file
- Compare two text files and generate a simple diff result


## Demo

```java
import com.zen.lib.file.TextFile;

import java.io.IOException;

public class Application {
  public static void main(String[] args) throws IOException {
    var homeDir = "/home/mehdi";

    var file = new TextFile("%s/2026-07-13-04-29-35.074-VirtualBoxVM-35329.log".formatted(homeDir));
    var secondFilePath = "%s/main.c".formatted(homeDir);

    var countResult = file.count();
    var diffResult = file.diff(secondFilePath);

    System.out.println(file.read(TextFile.ReadMethod.ENTIRE_FILE));
    System.out.println("\n-------------------------------\n");

    System.out.printf("Lines:           %d\n", countResult.lines());
    System.out.printf("Empty lines:     %d\n", countResult.emptyLines());
    System.out.printf("Words:           %d\n", countResult.words());
    System.out.printf("Characters:      %d\n", countResult.characters());

    System.out.println("\n-------------------------------\n");
    diffResult.forEach(System.out::println);
  }
}


```
## Optimizations

Used buffered operations and follow stream api algorithms to save memory and do operations more efficiently.

## Deployment

You have 2 options to install this library.

```bash
  cp -v native/shared/*.so /lib /lib64
  cp -v out/*.jars 'project_folder'
```

2. You can use Deployment script to install them.

```bash
  sudo python3 deployment.py 'project_folder'
```

## Tech Stack

**Core:** Java +21

**Deployment**: Python


## 🚀 About Me
Like to build architecture systems and high-performance stuff

* Machine learning
* CLI tools
* Automation
* Low-level programming


## Authors

- [Mehdi Lavasani](https://github.com/mehdiprgm)


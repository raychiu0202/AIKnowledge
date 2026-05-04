package cn.iocoder.aios.module.ai.tool.method;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 来自 Spring AI 官方文档
 *
 * Represents a person with basic information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(fluent = true)
public class Person {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String sex;
    private String ipAddress;
    private String jobTitle;
    private int age;
}

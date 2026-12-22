//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Alternative payment scheme instructions.
 * <p>
 * The first word of the instruction is used as the scheme name (e.g., "UV" for {@code "UV;UltraPay005;12345"}).
 * </p>
 */
public class AlternativeScheme implements Serializable {

    @Serial
    private static final long serialVersionUID = -8304082204378228870L;

    /** Scheme name length */
    private int nameLength;
    /** Payment instruction */
    private String instruction;

    /**
     * Creates a new instance.
     */
    public AlternativeScheme() {

    }

    /**
     * Creates an instance and sets the instruction.
     *
     * @param instruction the payment instruction
     */
    public AlternativeScheme(String instruction) {
        setInstruction(instruction);
    }

    /**
     * Gets the payment scheme name.
     *
     * @return the scheme name
     */
    public String getName() {
        return instruction != null ? instruction.substring(0, nameLength) : null;
    }

    /**
     * Gets the payment instruction.
     * <p>
     * The instruction starts with the scheme name, followed by a separator character
     * and a sequence of parameters separated by the same character, e.g., {@code "UV;UltraPay005;12345"}.
     * The scheme name is the first word of the instruction, i.e., everything up to the first character
     * that is not a letter, digit or underscore.
     * </p>
     *
     * @return the instruction
     */
    public String getInstruction() {
        return instruction;
    }

    /**
     * Sets the payment instruction.
     * <p>
     * The instruction starts with the scheme name, followed by a separator character
     * and a sequence of parameters separated by the same character, e.g., {@code "UV;UltraPay005;12345"}.
     * The scheme name is the first word of the instruction, i.e., everything up to the first character
     * that is not a letter, digit or underscore.
     * </p>
     *
     * @param instruction the instruction, or {@code null} for none
     */
    public void setInstruction(String instruction) {
        this.instruction = instruction;
        this.nameLength = findSeparatorIndex(instruction);
    }

    /**
     * Gets the instruction without the leading scheme name.
     *
     * @return the instruction, starting at the separator after the scheme name
     */
    public String getInstructionWithoutName() {
        return instruction.substring(nameLength);
    }

    private static final Pattern FIRST_WORD_PATTERN = Pattern.compile("^\\w+");

    private static int findSeparatorIndex(String instruction) {
        if (instruction == null)
            return 0;
        Matcher matcher = FIRST_WORD_PATTERN.matcher(instruction);
        return matcher.find() ? matcher.end() : 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        var that = (AlternativeScheme) o;
        return Objects.equals(instruction, that.instruction);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {

        return Objects.hash(instruction);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "AlternativeScheme{" +
                "instruction='" + instruction + '\'' +
                '}';
    }
}

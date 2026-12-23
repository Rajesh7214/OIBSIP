import java.util.List;

public class ExamData {
    public static List<Question> getQuestions() {
        return List.of(
                new Question(
                        "Which keyword is used to inherit a class in Java?",
                        new String[]{"implements", "extends", "inherits", "super"},
                        1
                ),
                new Question(
                        "What is the size of an int primitive in Java?",
                        new String[]{"2 bytes", "4 bytes", "8 bytes", "Depends on the OS"},
                        1
                ),
                new Question(
                        "Which collection does not allow duplicate elements?",
                        new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"},
                        2
                ),
                new Question(
                        "Which method is the entry point of a standalone Java application?",
                        new String[]{"start()", "run()", "init()", "main(String[] args)"},
                        3
                ),
                new Question(
                        "Which exception is thrown when dividing an integer by zero?",
                        new String[]{"NullPointerException", "ArithmeticException", "IOException", "NumberFormatException"},
                        1
                ),
                new Question(
                        "Which keyword prevents a variable's value from being reassigned?",
                        new String[]{"static", "const", "final", "abstract"},
                        2
                ),
                new Question(
                        "What does JVM stand for?",
                        new String[]{"Java Variable Manager", "Java Virtual Machine", "Java Visual Mode", "Joint Virtual Memory"},
                        1
                ),
                new Question(
                        "Which Swing component groups radio buttons so only one can be selected?",
                        new String[]{"JPanel", "ButtonGroup", "CardLayout", "JOptionPane"},
                        1
                ),
                new Question(
                        "Which SQL statement is used to retrieve data from a table?",
                        new String[]{"GET", "FETCH", "SELECT", "READ"},
                        2
                ),
                new Question(
                        "Which loop is guaranteed to execute its body at least once?",
                        new String[]{"for", "while", "do-while", "enhanced for"},
                        2
                )
        );
    }
}

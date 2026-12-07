import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    if (args.length == 1 && args[0].equals("--http")) {
      try {
        CalculatorHttpServer.start();
      } catch (IOException e) {
        throw new UncheckedIOException("Не удалось запустить HTTP-сервер", e);
      }
      return;
    }

    try (Scanner scanner = new Scanner(System.in)) {
      calculate(scanner, System.out);
    }
  }

  static void calculate(Scanner scanner, PrintStream output) {
    double currentResult;

    while (true) {
      if (!scanner.hasNext()) {
        break;
      }

      currentResult = scanner.nextDouble();

      while (scanner.hasNext()) {
        String command = scanner.next();

        if (command.equalsIgnoreCase("S")) {
          return;
        }

        if (command.equalsIgnoreCase("C")) {
          break;
        }

        if (!scanner.hasNext()) {
          return;
        }

        double secondOperand = scanner.nextDouble();

        switch (command) {
          case "+":
            currentResult += secondOperand;
            break;
          case "-":
            currentResult -= secondOperand;
            break;
          case "*":
            currentResult *= secondOperand;
            break;
          case "/":
            if (secondOperand == 0) {
              output.println("Ошибка: деление на ноль невозможно");
              continue;
            }

            currentResult /= secondOperand;
            break;
          default:
            output.println("Ошибка: неподдерживаемая операция " + command);
            continue;
        }

        output.println(currentResult);
      }
    }
  }
}

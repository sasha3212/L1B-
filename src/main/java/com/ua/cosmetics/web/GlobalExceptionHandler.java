package com.ua.cosmetics.web; // пакет веб-шару

import com.ua.cosmetics.exception.ProductNotFoundException; // виняток «товар не знайдено»
import com.ua.cosmetics.exception.ReviewNotFoundException; // виняток «відгук не знайдено»
import com.ua.cosmetics.web.dto.ErrorResponse; // формат відповіді з помилкою
import org.springframework.data.mapping.PropertyReferenceException; // виняток: немає такого поля
import org.springframework.http.HttpStatus; // HTTP-статуси (200, 404...)
import org.springframework.http.converter.HttpMessageNotReadableException; // виняток: тіло не JSON
import org.springframework.web.bind.MethodArgumentNotValidException; // виняток: @Valid не пройшов
import org.springframework.web.bind.MissingServletRequestParameterException; // виняток: немає параметра запиту
import org.springframework.web.bind.annotation.ExceptionHandler; // метод обробляє виняток
import org.springframework.web.bind.annotation.ResponseStatus; // задає HTTP-статус відповіді
import org.springframework.web.bind.annotation.RestControllerAdvice; // обробник помилок для всіх контролерів
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException; // виняток: неправильний тип параметра

import java.util.List; // список

/** Перетворює винятки на ErrorResponse, щоб усі помилки мали однаковий вигляд. */
@RestControllerAdvice // обробник помилок для всіх контролерів
public class GlobalExceptionHandler { // клас обробки помилок

    @ExceptionHandler(ProductNotFoundException.class) // ловимо «товар не знайдено»
    @ResponseStatus(HttpStatus.NOT_FOUND) // відповідаємо статусом 404
    public ErrorResponse notFound(ProductNotFoundException ex) { // метод для 404
        return new ErrorResponse(404, ex.getMessage()); // тіло з текстом помилки
    }

    @ExceptionHandler(ReviewNotFoundException.class) // ловимо «відгук не знайдено»
    @ResponseStatus(HttpStatus.NOT_FOUND) // відповідаємо статусом 404
    public ErrorResponse reviewNotFound(ReviewNotFoundException ex) { // метод для 404 відгуку
        return new ErrorResponse(404, ex.getMessage()); // тіло з текстом помилки
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) // ловимо помилки валідації @Valid
    @ResponseStatus(HttpStatus.BAD_REQUEST) // відповідаємо статусом 400
    public ErrorResponse invalid(MethodArgumentNotValidException ex) { // метод для помилок валідації
        List<String> details = ex.getBindingResult().getFieldErrors().stream() // беремо всі поля з помилками
                .map(f -> f.getField() + ": " + f.getDefaultMessage()) // "поле: повідомлення"
                .sorted() // сортуємо за алфавітом
                .toList(); // збираємо в список
        return new ErrorResponse(400, "Помилка валідації", details); // тіло з переліком помилок
    }

    @ExceptionHandler(HttpMessageNotReadableException.class) // ловимо зламаний JSON
    @ResponseStatus(HttpStatus.BAD_REQUEST) // відповідаємо статусом 400
    public ErrorResponse badJson() { // метод для зламаного JSON
        return new ErrorResponse(400, "Некоректний JSON"); // тіло з текстом помилки
    }

    /** ?sort=color — такого поля немає. */
    @ExceptionHandler(PropertyReferenceException.class) // ловимо сортування за неіснуючим полем
    @ResponseStatus(HttpStatus.BAD_REQUEST) // відповідаємо статусом 400
    public ErrorResponse badSort(PropertyReferenceException ex) { // метод для ?sort=color
        return new ErrorResponse(400, "Не можна сортувати за полем '" + ex.getPropertyName() + "'"); // тіло з назвою поля
    }

    @ExceptionHandler(MissingServletRequestParameterException.class) // ловимо відсутній обов'язковий параметр
    @ResponseStatus(HttpStatus.BAD_REQUEST) // відповідаємо статусом 400
    public ErrorResponse missingParam(MissingServletRequestParameterException ex) { // метод для відсутнього параметра
        return new ErrorResponse(400, "Не вказано параметр '" + ex.getParameterName() + "'"); // тіло з назвою параметра
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class) // ловимо неправильний тип параметра (/api/products/abc)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // відповідаємо статусом 400
    public ErrorResponse badParam(MethodArgumentTypeMismatchException ex) { // метод для неправильного типу
        return new ErrorResponse(400, "Некоректне значення параметра '" + ex.getName() + "'"); // тіло з назвою параметра
    }
}

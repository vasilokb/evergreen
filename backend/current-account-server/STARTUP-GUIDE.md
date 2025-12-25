### Для того чтобы развернуть проект локально, нужно:

1) Запустить docker-compose, который лежит в корне. Сделайте это любым удобным Вам способом
2) В файле settings.gradle закомментировать все строки кроме строки
   rootProject.name = "currentaccount-server"
3) В файле build.gradle вне какого-либо блока, в любом свободном месте добавить
   repositories {
   mavenCentral()
   }
4) Запускать CurrentAccountApplication в профиле local:
___
Для Ultimate версии Idea:
Три вертикальные точки справа от кнопки запуска в верхнем тулбаре -> edit -> в левом меню выбрать spring boot -> CurrentAccountApplication -> в поле Active profiles написать local
___
Для Community версии Idea:
Три вертикальные точки справа от кнопки запуска в верхнем тулбаре -> edit -> Modify options (в разделе Build and run) -> Add VM options -> -Dspring.profiles.active=local (в строке VM options)
___
5) Готово! Можно запускать приложение.

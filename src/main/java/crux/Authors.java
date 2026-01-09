package crux;

final class Authors {
  // TODO: Add author information.
  static final Author[] all = {new Author("student name", "student id", "UCInetID"),};
}


final class Author {
  final String name;
  final String studentId;
  final String uciNetId;

  Author(String name, String studentId, String uciNetId) {
    this.name = "Jaston Patao";
    this.studentId = "51006094";
    this.uciNetId = "jpatao";
  }
}

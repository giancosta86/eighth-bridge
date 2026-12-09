package info.gianlucacosta.helios.collections

object SmartFormat {
  implicit class SmartFormatSeq[T](self: Seq[T]) {
    def toSmartString: String =
      self.mkString(
        start="[",
        sep=", ",
        end="]"
      )
  }

  implicit class SmartFormatSet[T](self: Set[T]) {
    def toSmartString: String =
      self
        .toList
        .mkString(
          start="{",
          sep=", ",
          end="}"
        )
  }
}

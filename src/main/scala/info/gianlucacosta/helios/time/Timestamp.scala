package info.gianlucacosta.helios.time

object Timestamp {
  def now: Timestamp =
    System.nanoTime()
}

package info.gianlucacosta.helios

package object reflection {
  implicit class ClassExtensions(self: Class[_]) {
    def allTraits: Set[Class[_]] = {
      if (self == null)
        Set()
      else {
        val declaredInterfaces =
          self.getInterfaces.toSet

        val parentsOfDeclaredInterfaces =
          declaredInterfaces.flatMap(_.allTraits)

        val inheritedInterfaces =
          self.getSuperclass.allTraits

        declaredInterfaces ++ parentsOfDeclaredInterfaces ++ inheritedInterfaces
      }
    }
  }
}

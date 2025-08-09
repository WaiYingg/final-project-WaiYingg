package waiying.util

object Session {
  var currentUserEmail: Option[String] = None
  var role: Option[String] = None
  var branch: Option[String] = None

  def start(email: String, userRole: String, userBranch: String): Unit = {
    currentUserEmail = Some(email)
    role = Some(userRole)
    branch = Some(userBranch)
  }

  def clear(): Unit = {
    currentUserEmail = None
    role = None
    branch = None
  }

  def isLoggedIn: Boolean = currentUserEmail.isDefined
}

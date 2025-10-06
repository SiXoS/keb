package nu.keb.template.data;

import nu.keb.core.state.SString;

class UserState(val userName: SString, ) {
  fun clone(): UserState {
    return UserState()
  }
  fun updateFrom(source: UserState) {
    
  }
}

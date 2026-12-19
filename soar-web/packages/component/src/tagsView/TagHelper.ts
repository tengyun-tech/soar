import EventBus from "@soar/core/event/eventBus";
import EventName from '@soar/core/event/eventName'

export default {
  closeTag: function(tagId?:string){
    EventBus.emit(EventName.CLOSE_TAG, tagId);
  }
}

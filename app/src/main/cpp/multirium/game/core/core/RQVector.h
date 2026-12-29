//
// Created by x1y2z on 21.09.2023.
//

#ifndef CRIMSONRUSSIA_RQVECTOR_H
#define CRIMSONRUSSIA_RQVECTOR_H


class RQVector {

    union {
        struct {
            float x;
            float y;
            float z;
            float w;
        };
        struct {
            float r;
            float g;
            float b;
            float a;
        };
    };
};


#endif //CRIMSONRUSSIA_RQVECTOR_H
